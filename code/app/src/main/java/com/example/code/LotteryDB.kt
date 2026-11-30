package com.example.code

import androidx.compose.runtime.mutableStateListOf
import com.google.firebase.Firebase
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore

/**
 * Stores lotteries in Firestore, keyed by lottery ID.
 * Keeps a local copy of every lottery so lookups need no suspend functions.
 *
 * Outstanding Issues: N/A
 */
class LotteryDB {
    private val db = Firebase.firestore
    private val lotteriesRef = db.collection("lotteries")

    private val _lotteries = mutableStateListOf<Lottery>()

    /**
     * Saves a new lottery.
     *
     * @param lottery lottery to save
     */
    fun addLottery(lottery: Lottery) {
        lotteriesRef.document(lottery.lotteryID).set(lottery)
    }

    /**
     * Saves changes to a lottery, for example the drawn winners.
     *
     * @param lottery lottery with its new values
     */
    fun updateLottery(lottery: Lottery) {
        lotteriesRef.document(lottery.lotteryID).set(lottery)
    }

    /**
     * Deletes a whole lottery and the waiting list of every campsite in it.
     *
     * @param lottery lottery to delete
     * @param waitingListDB where the campsites' waiting lists live
     */
    fun deleteLottery(lottery: Lottery, waitingListDB: WaitingListDB) {
        lottery.campsiteIDs.forEach { waitingListDB.deleteWaitingList(it) }
        lotteriesRef.document(lottery.lotteryID).delete()
    }

    /**
     * Takes one campsite out of the lottery it is in and deletes that campsite's waiting list.
     * Call this when a campsite is deleted.
     * Entrants who also joined another campsite in the lottery stay in the draw.
     * A lottery left with no campsites is deleted.
     *
     * @param campsiteID campsite being removed
     * @param waitingListDB where the campsite's waiting list lives
     * @return IDs of the lotteries the campsite was taken out of
     */
    fun removeCampsite(campsiteID: String, waitingListDB: WaitingListDB): List<String> {
        waitingListDB.deleteWaitingList(campsiteID)
        val affected = _lotteries.toList().filter { campsiteID in it.campsiteIDs }
        affected.forEach { lottery ->
            lottery.campsiteIDs = lottery.campsiteIDs - campsiteID
            if (lottery.campsiteIDs.isEmpty()) {
                lotteriesRef.document(lottery.lotteryID).delete()
            } else {
                updateLottery(lottery)
            }
        }
        return affected.map { it.lotteryID }
    }

    /**
     * Finds every lottery an owner runs, from the local copy.
     *
     * @param owner campsite owner to look up
     * @return the owner's lotteries, empty if none
     */
    fun viewOwnLotteries(owner: User): List<Lottery> {
        return _lotteries.toList().filter { it.ownerID == owner.userID }
    }

    /**
     * Finds a lottery containing a given campsite ID, from the local copy.
     *
     * @param campsiteID campsite to look up
     * @return the lottery containing the campsite, or null if none
     */
    fun getLotteryForCampsite(campsiteID: String): Lottery? {
        return _lotteries.toList().find { campsiteID in it.campsiteIDs }
    }

    /**
     * Finds lotteries an entrant won but has not reserved or declined yet (US 01.04.01, US 01.04.02).
     *
     * @param entrantID entrant to look up
     * @return the entrant's unclaimed wins, empty if none
     */
    fun viewUnclaimedWins(entrantID: Int): List<Lottery> {
        return _lotteries.toList().filter { lottery ->
            lottery.status == LotteryStatus.COMPLETE &&
                    entrantID in lottery.winnerIDs &&
                    entrantID !in lottery.declinedIDs &&
                    entrantID !in lottery.claimedIDs
        }
    }

    /**
     * Records that a winner declined their win (US 01.04.03).
     * Only adds to declinedIDs, so the rest of the lottery is left as it is.
     *
     * @param lottery lottery that was won
     * @param entrantID winner who declined
     */
    fun declineWin(lottery: Lottery, entrantID: Int) {
        lotteriesRef.document(lottery.lotteryID).update("declinedIDs", FieldValue.arrayUnion(entrantID))
    }

    /**
     * Records that a winner reserved a campsite from this lottery, so the win can't be used again (US 01.04.01).
     * Only adds to claimedIDs, so the rest of the lottery is left as it is.
     *
     * @param lottery lottery that was won
     * @param entrantID winner who reserved
     */
    fun claimWin(lottery: Lottery, entrantID: Int) {
        lotteriesRef.document(lottery.lotteryID).update("claimedIDs", FieldValue.arrayUnion(entrantID))
    }

    /**
     * Updates local _lotteries list
     */
    init {
        lotteriesRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                return@addSnapshotListener
            }
            _lotteries.clear()
            snapshot?.documents?.forEach { document ->
                val lottery = document.toObject(Lottery::class.java)
                if (lottery != null) {
                    _lotteries.add(lottery)
                }
            }
        }
    }
}
