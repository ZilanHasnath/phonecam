package com.phonecam.network

import java.net.Inet4Address
import java.net.NetworkInterface

object NetworkAddress {
    fun local(): String? =
        NetworkInterface.getNetworkInterfaces().toList()
            .sortedByDescending { it.name.startsWith("wlan") }
            .flatMap { it.inetAddresses.toList() }
            .firstOrNull { it is Inet4Address && it.isSiteLocalAddress }
            ?.hostAddress
}
