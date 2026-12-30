rule SilentNET_PNG_Container
{
    meta:
        description = "PNG image with a large hIds chunk that carries the SilentNET payload"
        date = "2026-12-30"
        sha256 = "a98a739eab9112eca2913721d1197ba484d641ecee8415bdb6fd7cd3bd0f7882"
    strings:
        // Chunk name followed by a zlib header
        $chunk = { 68 49 64 73 78 (01 | 5E | 9C | DA) }
    condition:
        uint32be(0) == 0x89504E47 and uint32be(4) == 0x0D0A1A0A and
        for any i in (1..#chunk) : ( uint32be(@chunk[i] - 4) > 1000000 )
}

rule SilentNET_Stealer_PYD
{
    meta:
        description = "SilentNET app.pyd, matched by its constant decryption routine"
        date = "2026-12-30"
        sha256 = "d9a435d161e1809c2c6602cd21a17f0f52b115d9d6dc399f74e091068188f87b"
    strings:
        // Decryption loop; the table address is a wildcard
        $loop = { 0F B6 04 17 8D 4A F8 02 CB 0F B6 D9 48 33 D8 42 0F B6 9C 0B ?? ?? ?? ?? 48 83 FA 18 72 05 41 88 5C 10 F0 }
        // Eight position-dependent add and subtract steps
        $steps = { 80 C3 6F EB 21 80 C3 12 EB 1C 80 EB 68 EB 17 80 EB 1B EB 12 80 C3 61 EB 0D 80 EB 44 EB 08 80 C3 55 EB 03 80 EB 3D }
        // Start of the substitution table
        $sbox = { 2F 7B 1F 26 A6 74 E1 18 64 AA 4A 78 34 84 AC 9E 69 44 6E 02 F5 43 B3 C8 F7 BB 1D D9 4B FC F1 A4 }
    condition:
        uint16(0) == 0x5A4D and any of them
}

rule SilentNET_JAR_Loader
{
    meta:
        description = "SilentNET mod.jar, matched by the class names of this build"
        date = "2026-12-30"
        sha256 = "ee279107139004d4293105b63ddbca9d67e0efcd2fe5b7b1503083c4c93f9c51"
    strings:
        $c1 = "net/fabric/vjiypuzMqybhVfkzLarwc.class"
        $c2 = "net/fabric/znsdmltWsfofvsVnqjcniXweif.class"
        $c3 = "net/fabric/cDjjstjaey.class"
        $c4 = "net/fabric/fnodk_bb_qwy_mhbz.class"
        $c5 = "net/fabric/TDFOOC.class"
    condition:
        uint32be(0) == 0x504B0304 and 2 of them
}

rule SilentNET_Memory_Strings
{
    meta:
        description = "Decrypted SilentNET strings, intended for memory scans"
        date = "2026-12-30"
    strings:
        $s1 = "/shard/submitMinecraftLog"
        $s2 = "/shard/prefireMc"
        $s3 = "NtProfileIndex"
        $s4 = "IManagementEngine"
        $s5 = "svchost_d.log"
        $s6 = "x-cdn-origin-verify"
        $s7 = "0x9c0a507300fd902787bb193d80fca5ce6e1bff9a"
        $s8 = "Spawning stealer..."
        $s9 = "Starting ManagementEngine"
    condition:
        3 of them
}
