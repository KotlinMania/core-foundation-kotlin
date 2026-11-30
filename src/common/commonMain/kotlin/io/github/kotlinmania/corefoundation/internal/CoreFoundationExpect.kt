package io.github.kotlinmania.corefoundation.internal

import kotlin.concurrent.atomics.AtomicBoolean
import kotlin.concurrent.atomics.ExperimentalAtomicApi

internal class CfFoundValue(
    public val present: Boolean,
    public val rawValue: Long,
)

internal class CfKeysValuesRaw(
    public val keys: LongArray,
    public val values: LongArray,
)

internal class CfPropertyListReadRaw(
    public val plistRawPtr: Long,
    public val format: Long,
    public val errorRawPtr: Long,
)

internal class CfPropertyListWriteRaw(
    public val dataRawPtr: Long,
    public val errorRawPtr: Long,
)

@OptIn(ExperimentalAtomicApi::class)
internal expect object CfNative {
    fun createCfCleaner(rawPtr: Long, released: AtomicBoolean): Any?
    fun spawnThreadAndJoin(block: () -> Unit): CfThreadHandle
    fun posixOpen(path: String, oflag: Int, mode: Int): Int
    fun posixClose(fd: Int): Int

    // Base
    fun cfRetain(rawPtr: Long): Long
    fun cfRelease(rawPtr: Long)
    fun cfGetTypeID(rawPtr: Long): ULong
    fun cfGetRetainCount(rawPtr: Long): Long
    fun cfEqual(rawPtr1: Long, rawPtr2: Long): Boolean
    fun cfHash(rawPtr: Long): ULong
    fun cfShow(rawPtr: Long)
    fun cfCopyDescription(rawPtr: Long): Long
    fun cfNullPtr(): Long
    fun cfNullGetTypeID(): ULong
    fun cfAllocatorDefaultPtr(): Long
    fun cfAllocatorSystemDefaultPtr(): Long
    fun cfAllocatorMallocPtr(): Long
    fun cfAllocatorMallocZonePtr(): Long
    fun cfAllocatorNullPtr(): Long
    fun cfAllocatorUseContextPtr(): Long
    fun cfAllocatorGetTypeID(): ULong
    fun cfAllocatorCreateDeallocator(infoPtr: Long, deallocate: ((ptr: Long, info: Long) -> Unit)?): Long

    // String
    fun cfStringGetTypeID(): ULong
    fun cfStringCreateWithBytes(bytes: ByteArray, encoding: UInt, isExternalRepresentation: Boolean): Long
    fun cfStringGetLength(rawPtr: Long): Long
    fun cfStringToKotlinString(rawPtr: Long): String
    fun cfStringCompare(rawPtr1: Long, rawPtr2: Long, compareOptions: ULong): Long

    // Boolean & Number
    fun cfBooleanTruePtr(): Long
    fun cfBooleanFalsePtr(): Long
    fun cfBooleanGetTypeID(): ULong
    fun cfBooleanGetValue(rawPtr: Long): Boolean
    fun cfNumberGetTypeID(): ULong
    fun cfNumberCreateI32(value: Int): Long
    fun cfNumberCreateI64(value: Long): Long
    fun cfNumberCreateF32(value: Float): Long
    fun cfNumberCreateF64(value: Double): Long
    fun cfNumberGetI32(rawPtr: Long): Int?
    fun cfNumberGetI64(rawPtr: Long): Long?
    fun cfNumberGetF32(rawPtr: Long): Float?
    fun cfNumberGetF64(rawPtr: Long): Double?
    fun cfNumberCompare(rawPtr1: Long, rawPtr2: Long): Long

    // Data
    fun cfDataGetTypeID(): ULong
    fun cfDataCreate(bytes: ByteArray): Long
    fun cfDataCreateZeroCopy(bytes: ByteArray, onDeallocate: () -> Unit): Long
    fun cfDataGetLength(rawPtr: Long): Long
    fun cfDataGetBytePtrRaw(rawPtr: Long): Long
    fun cfDataGetBytes(rawPtr: Long): ByteArray

    // Date
    fun cfAbsoluteTimeGetCurrent(): Double
    fun cfDateGetTypeID(): ULong
    fun cfDateCreate(time: Double): Long
    fun cfDateGetAbsoluteTime(rawPtr: Long): Double
    fun cfDateCompare(rawPtr1: Long, rawPtr2: Long): Long

    // Array
    fun cfArrayGetTypeID(): ULong
    fun cfArrayCreateCFTypes(rawPtrs: LongArray): Long
    fun cfArrayCreateRawValues(rawValues: LongArray): Long
    fun cfArrayGetCount(rawPtr: Long): Long
    fun cfArrayGetValueAtIndex(rawPtr: Long, index: Long): Long
    fun cfArrayGetValues(rawPtr: Long, location: Long, length: Long): LongArray

    // Dictionary
    fun cfDictionaryGetTypeID(): ULong
    fun cfDictionaryCreateCFTypes(keys: LongArray, values: LongArray): Long
    fun cfDictionaryCreateMutable(capacity: Long): Long
    fun cfDictionaryCreateMutableCopy(capacity: Long, dictRawPtr: Long): Long
    fun cfDictionaryGetCount(rawPtr: Long): Long
    fun cfDictionaryContainsKey(rawPtr: Long, keyRawPtr: Long): Boolean
    fun cfDictionaryFindValue(rawPtr: Long, keyRawPtr: Long): CfFoundValue
    fun cfDictionaryGetKeysAndValues(rawPtr: Long): CfKeysValuesRaw
    fun cfDictionaryAddValue(rawPtr: Long, keyRawPtr: Long, valueRawPtr: Long)
    fun cfDictionarySetValue(rawPtr: Long, keyRawPtr: Long, valueRawPtr: Long)
    fun cfDictionaryReplaceValue(rawPtr: Long, keyRawPtr: Long, valueRawPtr: Long)
    fun cfDictionaryRemoveValue(rawPtr: Long, keyRawPtr: Long)
    fun cfDictionaryRemoveAllValues(rawPtr: Long)

    // Set
    fun cfSetGetTypeID(): ULong
    fun cfSetCreateCFTypes(rawPtrs: LongArray): Long
    fun cfSetGetCount(rawPtr: Long): Long
    fun cfSetContainsValue(rawPtr: Long, valueRawPtr: Long): Boolean
    fun cfSetGetValues(rawPtr: Long): LongArray

    // CharacterSet
    fun cfCharacterSetGetTypeID(): ULong
    fun cfCharacterSetGetPredefined(setId: Long): Long
    fun cfCharacterSetCreateWithCharactersInRange(location: Long, length: Long): Long
    fun cfCharacterSetCreateWithCharactersInString(stringRawPtr: Long): Long
    fun cfCharacterSetIsLongCharacterMember(rawPtr: Long, theChar: UInt): Boolean

    // AttributedString
    fun cfAttributedStringGetTypeID(): ULong
    fun cfAttributedStringCreate(stringRawPtr: Long, attributesRawPtr: Long): Long
    fun cfAttributedStringCreateMutable(maxLength: Long): Long
    fun cfAttributedStringGetLength(rawPtr: Long): Long
    fun cfAttributedStringGetString(rawPtr: Long): Long
    fun cfAttributedStringReplaceString(rawPtr: Long, location: Long, length: Long, replacementRawPtr: Long)
    fun cfAttributedStringSetAttribute(
        rawPtr: Long,
        location: Long,
        length: Long,
        attrNameRawPtr: Long,
        valueRawPtr: Long,
    )
    fun cfAttributedStringGetAttribute(rawPtr: Long, loc: Long, attrNameRawPtr: Long): Long

    // Error
    fun cfErrorDomainPOSIXPtr(): Long
    fun cfErrorDomainOSStatusPtr(): Long
    fun cfErrorDomainMachPtr(): Long
    fun cfErrorDomainCocoaPtr(): Long
    fun cfErrorGetTypeID(): ULong
    fun cfErrorCreate(domainRawPtr: Long, code: Long, userInfoRawPtr: Long): Long
    fun cfErrorGetDomain(rawPtr: Long): Long
    fun cfErrorGetCode(rawPtr: Long): Long
    fun cfErrorCopyDescription(rawPtr: Long): Long
    fun cfErrorCopyUserInfo(rawPtr: Long): Long

    // URL
    fun cfUrlGetTypeID(): ULong
    fun cfUrlCreateWithString(urlStringRawPtr: Long, baseUrlRawPtr: Long): Long
    fun cfUrlCreateFromFileSystemRepresentation(pathBytes: ByteArray, isDirectory: Boolean): Long
    fun cfUrlCreateWithFileSystemPath(filePathRawPtr: Long, pathStyle: Long, isDirectory: Boolean): Long
    fun cfUrlCreateWithFileSystemPathRelativeToBase(
        filePathRawPtr: Long,
        pathStyle: Long,
        isDirectory: Boolean,
        baseUrlRawPtr: Long,
    ): Long
    fun cfUrlGetFileSystemRepresentation(rawPtr: Long, resolveAgainstBase: Boolean, maxBufLen: Int): ByteArray?
    fun cfUrlGetString(rawPtr: Long): Long
    fun cfUrlCopyFileSystemPath(rawPtr: Long, pathStyle: Long): Long
    fun cfUrlCopyAbsoluteURL(rawPtr: Long): Long
    fun cfUrlGetBytesLength(rawPtr: Long): Long
    fun cfUrlGetBytes(rawPtr: Long): ByteArray

    // Bundle
    fun cfBundleGetTypeID(): ULong
    fun cfBundleCreate(bundleUrlRawPtr: Long): Long
    fun cfBundleGetBundleWithIdentifier(identifierRawPtr: Long): Long
    fun cfBundleGetFunctionPointerForName(rawPtr: Long, functionNameRawPtr: Long): Long
    fun cfBundleGetMainBundle(): Long
    fun cfBundleGetInfoDictionary(rawPtr: Long): Long
    fun cfBundleCopyExecutableURL(rawPtr: Long): Long
    fun cfBundleCopyBundleURL(rawPtr: Long): Long
    fun cfBundleCopyResourcesDirectoryURL(rawPtr: Long): Long
    fun cfBundleCopyPrivateFrameworksURL(rawPtr: Long): Long
    fun cfBundleCopySharedSupportURL(rawPtr: Long): Long

    // PropertyList
    fun cfPropertyListCreateWithData(dataRawPtr: Long, options: ULong): CfPropertyListReadRaw
    fun cfPropertyListCreateData(plistRawPtr: Long, format: Long, options: ULong): CfPropertyListWriteRaw
    fun cfPropertyListIsValid(plistRawPtr: Long, format: Long): Boolean

    // TimeZone
    fun cfTimeZoneGetTypeID(): ULong
    fun cfTimeZoneCopyDefault(): Long
    fun cfTimeZoneCopySystem(): Long
    fun cfTimeZoneResetSystem()
    fun cfTimeZoneCreateWithTimeIntervalFromGMT(interval: Double): Long
    fun cfTimeZoneCreateWithName(nameRawPtr: Long, tryAbbrev: Boolean): Long
    fun cfTimeZoneGetSecondsFromGMT(rawPtr: Long, absTime: Double): Double
    fun cfTimeZoneGetName(rawPtr: Long): Long

    // UUID
    fun cfUuidGetTypeID(): ULong
    fun cfUuidCreate(): Long
    fun cfUuidCreateFromBytes(bytes: ByteArray): Long
    fun cfUuidGetBytes(rawPtr: Long): ByteArray
    fun cfUuidCreateString(rawPtr: Long): Long

    // FileDescriptor
    fun cfFileDescriptorGetTypeID(): ULong
    fun cfFileDescriptorCreate(
        fd: Int,
        closeOnInvalidate: Boolean,
        userInfoPtr: Long,
        callout: ((fdRawPtr: Long, callbackTypes: ULong, infoPtr: Long) -> Unit)?,
    ): Long
    fun cfFileDescriptorGetNativeDescriptor(rawPtr: Long): Int
    fun cfFileDescriptorGetContextInfo(rawPtr: Long): Long
    fun cfFileDescriptorEnableCallBacks(rawPtr: Long, callbackTypes: ULong)
    fun cfFileDescriptorDisableCallBacks(rawPtr: Long, callbackTypes: ULong)
    fun cfFileDescriptorInvalidate(rawPtr: Long)
    fun cfFileDescriptorIsValid(rawPtr: Long): Boolean
    fun cfFileDescriptorCreateRunLoopSource(rawPtr: Long, order: Long): Long

    // MachPort
    fun cfMachPortGetTypeID(): ULong
    fun cfMachPortCreateRunLoopSource(rawPtr: Long, order: Long): Long
    fun cfMachPortGetPort(rawPtr: Long): UInt
    fun cfMachPortInvalidate(rawPtr: Long)
    fun cfMachPortIsValid(rawPtr: Long): Boolean

    // RunLoop
    fun cfRunLoopDefaultModePtr(): Long
    fun cfRunLoopCommonModesPtr(): Long
    fun cfRunLoopGetTypeID(): ULong
    fun cfRunLoopGetCurrent(): Long
    fun cfRunLoopGetMain(): Long
    fun cfRunLoopRun()
    fun cfRunLoopRunInMode(modeRawPtr: Long, seconds: Double, returnAfterSourceHandled: Boolean): Int
    fun cfRunLoopStop(rawPtr: Long)
    fun cfRunLoopWakeUp(rawPtr: Long)
    fun cfRunLoopCopyCurrentMode(rawPtr: Long): Long
    fun cfRunLoopContainsTimer(rawPtr: Long, timerRawPtr: Long, modeRawPtr: Long): Boolean
    fun cfRunLoopAddTimer(rawPtr: Long, timerRawPtr: Long, modeRawPtr: Long)
    fun cfRunLoopRemoveTimer(rawPtr: Long, timerRawPtr: Long, modeRawPtr: Long)
    fun cfRunLoopContainsSource(rawPtr: Long, sourceRawPtr: Long, modeRawPtr: Long): Boolean
    fun cfRunLoopAddSource(rawPtr: Long, sourceRawPtr: Long, modeRawPtr: Long)
    fun cfRunLoopRemoveSource(rawPtr: Long, sourceRawPtr: Long, modeRawPtr: Long)
    fun cfRunLoopContainsObserver(rawPtr: Long, observerRawPtr: Long, modeRawPtr: Long): Boolean
    fun cfRunLoopAddObserver(rawPtr: Long, observerRawPtr: Long, modeRawPtr: Long)
    fun cfRunLoopRemoveObserver(rawPtr: Long, observerRawPtr: Long, modeRawPtr: Long)
    fun cfRunLoopTimerGetTypeID(): ULong
    fun cfRunLoopTimerCreate(
        fireDate: Double,
        interval: Double,
        flags: ULong,
        order: Long,
        userInfoPtr: Long,
        callout: (timerRawPtr: Long, infoPtr: Long) -> Unit,
    ): Long
    fun cfRunLoopTimerInvalidate(rawPtr: Long)
    fun cfRunLoopTimerIsValid(rawPtr: Long): Boolean
    fun cfRunLoopSourceGetTypeID(): ULong
    fun cfRunLoopSourceInvalidate(rawPtr: Long)
    fun cfRunLoopSourceIsValid(rawPtr: Long): Boolean
    fun cfRunLoopSourceSignal(rawPtr: Long)
    fun cfRunLoopObserverGetTypeID(): ULong
    fun cfRunLoopObserverCreate(
        activities: ULong,
        repeats: Boolean,
        order: Long,
        userInfoPtr: Long,
        callout: (observerRawPtr: Long, activity: ULong, infoPtr: Long) -> Unit,
    ): Long
    fun cfRunLoopObserverInvalidate(rawPtr: Long)
    fun cfRunLoopObserverIsValid(rawPtr: Long): Boolean
}

internal interface CfThreadHandle {
    fun join()
}
