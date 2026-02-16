@file:OptIn(BetaInteropApi::class)

package app.data.network

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.readBytes
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import platform.Foundation.NSData
import platform.Foundation.NSError
import platform.Foundation.NSHTTPURLResponse
import platform.Foundation.NSURLConnection
import platform.Foundation.NSMutableURLRequest
import platform.Foundation.NSURL
import platform.Foundation.NSURLRequestReloadIgnoringLocalCacheData
import platform.Foundation.NSURLResponse
import platform.Foundation.dataWithBytes
import platform.Foundation.sendSynchronousRequest
import platform.Foundation.setHTTPBody
import platform.Foundation.setHTTPMethod
import platform.Foundation.setValue

class FoundationHttpTransport : HttpTransport {
    @OptIn(ExperimentalForeignApi::class)
    override fun execute(request: HttpTransportRequest): HttpTransportResponse = memScoped {
        val url = NSURL(string = request.url)
        val nativeRequest = NSMutableURLRequest(
            uRL = url,
            cachePolicy = NSURLRequestReloadIgnoringLocalCacheData,
            timeoutInterval = request.timeoutSeconds
        )
        nativeRequest.setHTTPMethod(request.method)
        request.headers.forEach { (key, value) ->
            nativeRequest.setValue(value, key)
        }
        if (request.body != null) {
            nativeRequest.setHTTPBody(request.body.encodeToByteArray().toNSData())
        }

        val responseRef = alloc<ObjCObjectVar<NSURLResponse?>>()
        val errorRef = alloc<ObjCObjectVar<NSError?>>()
        responseRef.value = null
        errorRef.value = null

        val responseData = NSURLConnection.sendSynchronousRequest(
            request = nativeRequest,
            returningResponse = responseRef.ptr,
            error = errorRef.ptr
        )

        val statusCode = (responseRef.value as? NSHTTPURLResponse)?.statusCode?.toInt()
        val responseBody = responseData?.toUtf8String()
        val errorMessage = errorRef.value?.localizedDescription
        HttpTransportResponse(
            statusCode = statusCode,
            body = responseBody,
            errorMessage = errorMessage
        )
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ByteArray.toNSData(): NSData =
    usePinned { pinned -> NSData.dataWithBytes(bytes = pinned.addressOf(0), length = size.toULong()) }

@OptIn(ExperimentalForeignApi::class)
private fun NSData.toUtf8String(): String {
    val rawBytes = bytes?.reinterpret<ByteVar>() ?: return ""
    return rawBytes.readBytes(length.toInt()).decodeToString()
}
