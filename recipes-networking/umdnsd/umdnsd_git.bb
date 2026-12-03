# Copyright (C) 2015 Khem Raj <raj.khem@gmail.com>
# Released under the MIT license (see COPYING.MIT for the terms)

DESCRIPTION = "OpenWrt MDNS daemon"
HOMEPAGE = "http://git.openwrt.org/?p=project/mdnsd.git;a=summary"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://main.c;beginline=1;endline=12;md5=ce0be9da20a926574bf76c1285343bef"
SECTION = "base"
DEPENDS = "json-c libcap libubox ubus udebug"

SRC_URI = "git://git.openwrt.org/project/mdnsd.git;protocol=https;branch=master \
          "
SRCREV = "defe7ccfd20281b9ef4dfa45437813386a64f8ba"


inherit cmake pkgconfig openwrt-services openwrt

TARGET_CFLAGS:append = " -Wno-error=array-bounds"

FILES:${PN}  += "${libdir}/*"
