import CoreFoundationKotlin
import Testing

@Suite("CoreFoundationKotlin Swift Export Tests")
struct CoreFoundationExportTests {
    @Test("CFString round-trip UTF-8, equality, and CFType conversion")
    func testCFStringRoundTripAndCFType() {
        let str = string.CFString.Companion.shared.new(string: "Hello, CoreFoundation!")
        #expect(str.toString() == "Hello, CoreFoundation!")
        #expect(str.intoString() == "Hello, CoreFoundation!")
        #expect(str.charLen() == 22)

        let str2 = string.toCFString("Hello, CoreFoundation!")
        #expect(str == str2)
        #expect(str.eq(other: str2))

        let cfObj = str.clone().intoCftype()
        #expect(base.CFGetRetainCount(cf: cfObj.asCftypeRef()) >= 1)
        #expect(base.CFGetTypeID(cf: cfObj.asCftypeRef()) == string.CFString.Companion.shared.typeId())

        cfObj.drop()
        str2.drop()
        str.drop()
    }

    @Test("CFBoolean true and false values")
    func testCFBooleanValues() {
        let bTrue = boolean.CFBoolean.Companion.shared.trueValue()
        let bFalse = boolean.CFBoolean.Companion.shared.from(value: false)
        #expect(bTrue.toBoolean() == true)
        #expect(bTrue.intoBoolean() == true)
        #expect(bFalse.toBoolean() == false)
        #expect(bFalse.intoBoolean() == false)
        #expect(bTrue != bFalse)

        bFalse.drop()
        bTrue.drop()
    }

    @Test("CFNumber integer and floating-point conversions")
    func testCFNumberConversions() {
        let nInt = number.CFNumber.Companion.shared.fromI64(value: 42)
        let nFloat = number.CFNumber.Companion.shared.fromF64(value: 3.5)

        #expect(nInt.toI64() == 42)
        #expect(nInt.toI32() == 42)
        #expect(nFloat.toF64() == 3.5)

        nFloat.drop()
        nInt.drop()
    }

    @Test("CFDate ordering and absolute time")
    func testCFDateOrdering() {
        let earlier = date.CFDate.Companion.shared.new(time: 1234.5)
        let later = date.CFDate.Companion.shared.new(time: 5678.0)
        #expect(earlier.absTime() == 1234.5)
        #expect(earlier < later)
        #expect(later > earlier)

        let now = date.CFDate.Companion.shared.now()
        #expect(now.absTime() > 0.0)

        now.drop()
        later.drop()
        earlier.drop()
    }

    @Test("CFURL file path round-trip")
    func testCFURLFilePathRoundTrip() throws {
        let frameworkPath = "/System/Library/Frameworks/CoreFoundation.framework"
        let fileUrl = try #require(
            url.CFURL.Companion.shared.fromPath(path: frameworkPath, isDirectory: true)
        )
        #expect(fileUrl.toPath() == frameworkPath)

        let urlStr = fileUrl.getString()
        #expect(urlStr.toString().contains("CoreFoundation.framework"))

        urlStr.drop()
        fileUrl.drop()
    }

    @Test("CFUUID generation and Uuid round-trip")
    func testCFUUIDRoundTrip() {
        let u1 = uuid.CFUUID.Companion.shared.new()
        let u2 = uuid.CFUUID.Companion.shared.new()
        #expect(u1 != u2)

        let cfStr = u1.toCFString()
        #expect(cfStr.charLen() == 36)

        let rustUuid = u1.toUuid()
        let roundTrip = uuid.CFUUID.Companion.shared.from(uuid: rustUuid)
        #expect(u1 == roundTrip)

        roundTrip.drop()
        cfStr.drop()
        u2.drop()
        u1.drop()
    }

    @Test("CFTimeZone UTC and system timezone")
    func testCFTimeZoneNames() {
        let utc = timezone.CFTimeZone.Companion.shared.new(interval: 0.0)
        let utcName = utc.name()
        #expect(!utcName.toString().isEmpty)

        let sysTz = timezone.CFTimeZone.Companion.shared.system()
        let sysName = sysTz.name()
        #expect(!sysName.toString().isEmpty)

        sysName.drop()
        sysTz.drop()
        utcName.drop()
        utc.drop()
    }

    @Test("CFError domain, code, and description")
    func testCFErrorProperties() {
        let domain = string.CFString.Companion.shared.new(
            string: "io.github.kotlinmania.corefoundation.swift"
        )
        let cfErr = error.CFError.Companion.shared.withDomain(domain: domain, code: 404)
        #expect(cfErr.code() == 404)

        let errDomain = cfErr.domain()
        #expect(errDomain.toString() == "io.github.kotlinmania.corefoundation.swift")

        let errDesc = cfErr.description()
        #expect(!errDesc.toString().isEmpty)

        errDesc.drop()
        errDomain.drop()
        cfErr.drop()
        domain.drop()
    }

    @Test("CFArray and CFPropertyList XML serialization round-trip")
    func testCFArrayAndPropertyListSerialization() {
        let arr = array.CFArray.Companion.shared.fromCopyableU32(elems: [10, 20, 30])
        #expect(arr.len() == 3)

        let plistInput = string.CFString.Companion.shared.new(string: "plist-payload")
        let dataResult = propertylist.createData(
            propertyList: plistInput.asCftypeRef(),
            format: 100
        )
        #expect(dataResult.isOk == true)
        let xmlData = dataResult.unwrap()
        #expect(xmlData.len() > 0)

        let parsedResult = propertylist.createWithData(data: xmlData, options: 0)
        #expect(parsedResult.isOk == true)
        let parsed = parsedResult.unwrap()
        #expect(parsed.format == 100)

        let plistWrapper = propertylist.CFPropertyList.Companion.shared.wrapUnderCreateRule(
            obj: propertylist.CFPropertyListRef.Companion.shared.fromVoidPtr(ptr: parsed.propertyList)
        )
        #expect(base.CFGetRetainCount(cf: plistWrapper.asCftypeRef()) >= 1)

        plistWrapper.drop()
        xmlData.drop()
        plistInput.drop()
        arr.drop()
    }
}
