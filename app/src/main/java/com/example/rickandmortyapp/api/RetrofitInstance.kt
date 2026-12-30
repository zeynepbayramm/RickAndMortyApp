package com.example.rickandmortyapp.api

import okhttp3.Dns
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.dnsoverhttps.DnsOverHttps
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.net.InetAddress
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

object RetrofitInstance {

    val okHttpClient: OkHttpClient by lazy { createClient() }

    val api: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://rickandmortyapi.com/api/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val characterApi: CharacterApi by lazy { api.create(CharacterApi::class.java) }

    private fun createClient(): OkHttpClient {
        val bootstrapClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()

        val dnsOverHttps = DnsOverHttps.Builder()
            .client(bootstrapClient)
            .url("https://dns.google/dns-query".toHttpUrl())
            .bootstrapDnsHosts(
                InetAddress.getByAddress(byteArrayOf(8, 8, 8, 8)),
                InetAddress.getByAddress(byteArrayOf(8, 8, 4, 4))
            )
            .includeIPv6(false)
            .build()

        return bootstrapClient.newBuilder()
            .dns(FallbackDns(dnsOverHttps))
            .build()
    }
}

private class FallbackDns(
    private val dnsOverHttps: Dns
) : Dns {
    override fun lookup(hostname: String): List<InetAddress> {
        return try {
            Dns.SYSTEM.lookup(hostname)
        } catch (_: UnknownHostException) {
            dnsOverHttps.lookup(hostname)
        }
    }
}
