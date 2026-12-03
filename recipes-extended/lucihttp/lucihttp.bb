# SPDX-FileCopyrightText: 2021 Bosch Sicherheitssysteme GmbH
#
# SPDX-License-Identifier: MIT

DESCRIPTION = "LuCI HTTP utility library"
HOMEPAGE = "https://github.com/jow-/lucihttp"

LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=a6b7565d075eb26cd08b6ac739db35e3"

DEPENDS:class-target += " lua5.1 ucode"

SRCREV = "9b5b683fbb2bb0010aa031d620d0ab8105516757"
SRC_URI = "git://github.com/jow-/lucihttp.git;branch=master;protocol=https"


inherit cmake pkgconfig openwrt-lua

# Do not build tests
EXTRA_OECMAKE += "-DBUILD_TESTS=OFF"

RDEPENDS:${PN} = "lua5.1 ucode"
