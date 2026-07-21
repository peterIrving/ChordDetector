package com.example.kmpsample.signalProcessing

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.get
import kotlinx.cinterop.memScoped
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import platform.AVFAudio.AVAudioEngine
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryRecord
import platform.AVFAudio.setActive
import platform.AVFAudio.setPreferredSampleRate
import kotlinx.cinterop.*
import platform.Foundation.NSError


@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
class IOSAudioPlayer(private val requestedSampleRate: Int): AudioPlayer {

    private var actualSampleRate = requestedSampleRate

    override val sampleRate: Int
        get() = actualSampleRate

    override fun samples(): Flow<FloatArray> = callbackFlow {
        val session = AVAudioSession.sharedInstance()
        session.setCategory(AVAudioSessionCategoryRecord, error = null)
        session.setPreferredSampleRate(requestedSampleRate.toDouble(), error = null)
        session.setActive(true, error = null)

        val engine = AVAudioEngine()
        val inputNode = engine.inputNode
        val format = inputNode.inputFormatForBus(0u)
        /// Defensive sample rate calculation - Apparently IOS won't necessarily
        /// set sample rate to the requested rate.
        actualSampleRate = format.sampleRate.toInt()

        inputNode.installTapOnBus(0u, bufferSize = 2048u, format = format) { buffer, _ ->
            if(format.sampleRate.toInt() != actualSampleRate) actualSampleRate = format.sampleRate.toInt()
            val channelData = buffer?.floatChannelData?.get(0)
            val frameLength = buffer?.frameLength?.toInt() ?: 0
            if (channelData != null && frameLength > 0) {
                trySend(FloatArray(frameLength) { i -> channelData[i] })
            }
        }

        engine.prepare()
//        engine.startAndReturnError( null)
        /// error handling gets weird with the C-interop bridge
        memScoped {
            val errorPtr = alloc<ObjCObjectVar<NSError?>>()
            engine.startAndReturnError(errorPtr.ptr)

            val error = errorPtr.value
            if (error != null) {
                close(IllegalStateException("Failed to start audio engine: ${error.localizedDescription}"))
                return@callbackFlow
            }
        }

        awaitClose {
            inputNode.removeTapOnBus(0u)
            engine.stop()
            session.setActive(false, error = null)
        }
    }



}

fun getAudioPlayer(requestedSampleRate: Int): AudioPlayer = IOSAudioPlayer(requestedSampleRate)