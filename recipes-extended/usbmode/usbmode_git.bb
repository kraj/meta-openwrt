# Copyright (C) 2015 Khem Raj <raj.khem@gmail.com>
# Released under the MIT license (see COPYING.MIT for the terms)

DESCRIPTION = "usbmode - usb_modeswitch replacement"
HOMEPAGE = "http://git.openwrt.org/?p=project/usbmode.git;a=summary"
LICENSE = "LicenseRef-PD"
LIC_FILES_CHKSUM = "file://${COREBASE}/meta/files/common-licenses/PD;md5=b3597d12946881e13cb3b548d1173851"
SECTION = "base"
DEPENDS = "libusb libubox"

SRC_URI = "git://git.openwrt.org/project/usbmode.git;protocol=https;branch=master \
           file://0001-usbmode-Drop-the-unused-verbose-counter.patch \
           "

SRCREV = "9b4d0a6e25d5b9f5be9e9c7b6dbf1961763d0b93"


inherit cmake pkgconfig openwrt

FILES:${PN}  += "${libdir}/*"
FILES:${PN}-dbg  += "${libdir}/lua/5.*/.debug"
