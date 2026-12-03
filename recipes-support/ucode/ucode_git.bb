LICENSE = "ISC"
LIC_FILES_CHKSUM = "file://LICENSE;md5=b42eb47dc3802282b0d1be1bc8f5336c \
                    file://debian/copyright;md5=9cccc7e1ed4e7a7ba0cec808019555f7"

SRC_URI = "git://github.com/jow-/ucode.git;protocol=https;branch=master"

# Modify these as desired
PV = "1.0+git"
SRCREV = "b885dd0fe1e974551fb1233ca5f3aa74d80b74d9"
PROVIDES = "ucode"


DEPENDS = "json-c libubox ubus uci"

inherit cmake pkgconfig python3native

# Specify any options you want to pass to cmake using EXTRA_OECMAKE:
EXTRA_OECMAKE = "\
	-DFS_SUPPORT=ON \
	-DMATH_SUPPORT=ON \
	-DNL80211_SUPPORT=OFF \
	-DRESOLV_SUPPORT=OFF \
	-DRTNL_SUPPORT=OFF \
	-DSTRUCT_SUPPORT=ON \
	-DUBUS_SUPPORT=ON \
	-DUCI_SUPPORT=ON \
	-DULOOP_SUPPORT=ON \
	"

PACKAGECONFIG ??= "zlib"
PACKAGECONFIG[digest] = "-DDIGEST_SUPPORT=ON,-DDIGEST_SUPPORT=OFF,libmd"
PACKAGECONFIG[zlib] = "-DZLIB_SUPPORT=ON,-DZLIB_SUPPORT=OFF,zlib"

