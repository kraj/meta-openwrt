# Copyright (C) 2018 Daniel Dickinson <cshored@thecshore.com>
# Released under the MIT license (see COPYING.MIT for the terms)

SUMMARY = "OpenWrt DHCP/DHCPv6(-PD)/RA Server & Relay"
HOMEPAGE = "http://git.openwrt.org/?p=project/odhcpd.git;a=summary"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://src/odhcpd.c;beginline=1;endline=13;md5=fd2368cea0d691aab0a9289bfa1fae3e"
SECTION = "base"
DEPENDS = "libubox ubus libnl-tiny uci"

FILESEXTRAPATHS:prepend = "${THIDIR}/${PN}:"

SRC_URI = "git://git.openwrt.org/project/odhcpd.git;protocol=https;branch=master;name=odhcpd \
           file://0001-Fix-build-with-clang.patch \
          "

SRCREV_odhcpd = "5d7be43f8b9dec0eb47e245cfab81108bb131273"

OF = "${OPENWRT_BASEPATH}/package/network/services/odhcpd/files"

inherit cmake pkgconfig openwrt openwrt-services openwrt-base-files

SRCREV_openwrt = "${OPENWRT_SRCREV}"

EXTRA_OECMAKE:append = " -DUBUS=1"

do_install:append() {
    install -Dm 0644 ${OF}/odhcpd.defaults ${D}${sysconfdir}/uci-defaults/odhcpd
    install -Dm 0755 ${OF}/odhcpd.init ${D}${sysconfdir}/init.d/odhcpd
    install -Dm 0755 ${OF}/odhcpd-update ${D}${sbindir}/odhcpd-update
}

FILES:${PN} += "\
               ${sysconfdir}/uci-defaults/odhcpd.defaults \
               ${sysconfdir}/init.d/odhcpd \
               ${sbindir}/odhcpd-update \
               "

RDEPENDS:${PN} += "base-files-scripts-openwrt"
