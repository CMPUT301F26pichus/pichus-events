package com.example.code

/**
 * A notification sent to one user: a message plus what it is about.
 *
 * Outstanding Issues: N/A
 *
 * @property message who sent it, who gets it, the text and the time
 * @property type what the notification is about
 * @property lotteryID lottery this notification is about, empty if it isn't about a lottery (US 01.04.01)
 */
class Notification(
    var message: Message = Message(),
    var type: NotificationType = NotificationType.OWNER_ANNOUNCEMENT,
    var lotteryID: String = ""

)
