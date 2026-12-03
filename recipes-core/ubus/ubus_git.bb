# Copyright (C) 2015 Khem Raj <raj.khem@gmail.com>
# Released under the MIT license (see COPYING.MIT for the terms)

DESCRIPTION = "OpenWrt system message/RPC bus"
HOMEPAGE = "https://git.openwrt.org/?p=project/ubus.git;a=summary"
LICENSE = "LGPL-2.1-only"
LIC_FILES_CHKSUM = "file://ubusd.c;beginline=1;endline=12;md5=1b6a7aecd35bdd25de35da967668485d"
SECTION = "base"
DEPENDS = "json-c libubox"

SRC_URI = "git://git.openwrt.org/project/ubus.git;protocol=https;branch=master"

SRCREV = "24864e7840b3a02a9ef76284a373f6b2f00b8a9b"


inherit cmake pkgconfig openwrt

do_install:append () {
    openwrt_base_sbin_link /usr/sbin/ubusd
}

TOOLCHAIN = "gcc"
