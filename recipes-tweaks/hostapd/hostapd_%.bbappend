# Copyright (C) 2015 Khem Raj <raj.khem@gmail.com>

# Released under the MIT license (see COPYING.MIT for the terms)

FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"

SRCREV_openwrt = "${OPENWRT_SRCREV}"

inherit openwrt openwrt-base-files

do_install:append() {
    WS=${OPENWRT_BASEPATH}/package/network/config/wifi-scripts/files/lib
    install -Dm 0644 $WS/netifd/hostapd.sh ${D}${base_libdir}/netifd/hostapd.sh
    install -Dm 0755 $WS/netifd/wireless/mac80211.sh ${D}${base_libdir}/netifd/wireless/mac80211.sh
    install -Dm 0644 $WS/wifi/mac80211.uc ${D}${base_libdir}/wifi/mac80211.uc
}

FILES:${PN} += "\
               ${base_libdir}/netifd/hostapd.sh \
               ${base_libdir}/wifi/mac80211.uc \
               ${base_libdir}/netifd/wireless/mac80211.sh \
"
