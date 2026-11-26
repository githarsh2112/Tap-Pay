# Backend fix required for offline sync

The supplied backend has a DTO issue in `TransactionSyncItem.java`:

```java
public UUID senderDeviceId() {
    return senderId;
}
```

`SyncServiceImpl` compares `item.senderDeviceId()` to the device making the sync request. Because the method currently returns `senderId`, a normal device UUID will not match the sender user UUID, so offline sync will be rejected as `INVALID_DEVICE`.

## Recommended fix

Add the sender device ID to the sync item:

```java
public record TransactionSyncItem(
    UUID txId,
    UUID senderId,
    UUID receiverId,
    UUID senderDeviceId,
    BigDecimal amount,
    String currency,
    String nonce,
    Long timestamp,
    String signature
) {}
```

Then the Android client can send the actual device ID. Update the Kotlin model accordingly:

```kotlin
data class TransactionSyncItem(
    val txId: String,
    val senderId: String,
    val receiverId: String,
    val senderDeviceId: String,
    val amount: BigDecimal,
    val currency: String,
    val nonce: String,
    val timestamp: Long,
    val signature: String
)
```

And construct it from `LocalTransaction.senderDeviceId`.

This is a correction to the supplied backend contract, not a frontend workaround. The frontend currently mirrors the existing backend DTO so it remains source-compatible until this patch is applied.
