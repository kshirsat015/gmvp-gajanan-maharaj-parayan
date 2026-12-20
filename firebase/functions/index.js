/**
 * GMVP Cloud Functions (Node 20 / Firebase Functions v2)
 *
 * 1. Sends FCM pickup notifications when a floating Adhyay handover remains
 *    unclaimed beyond the group's escalation window.
 * 2. Keeps global leaderboard pulse (`stats/global`) aggregated securely.
 */
const { onSchedule } = require("firebase-functions/v2/scheduler");
const admin = require("firebase-admin");

admin.initializeApp();
const db = admin.firestore();

exports.notifyUnclaimedFloatingAdhyays = onSchedule("every 30 minutes", async () => {
  const now = Date.now();
  const groupsSnap = await db.collection("groups").get();

  for (const doc of groupsSnap.docs) {
    const group = doc.data();
    const escalationMs = (group.escalationHours || 2) * 60 * 60 * 1000;
    const floatingUnclaimed = (group.assignments || []).filter(
      (a) =>
        a.status === "FLOATING" &&
        a.releasedAtMillis &&
        !a.notifiedEscalation &&
        now - a.releasedAtMillis >= escalationMs
    );

    if (floatingUnclaimed.length === 0) continue;

    const topic = `group_${doc.id}`;
    for (const a of floatingUnclaimed) {
      await admin.messaging().send({
        topic,
        notification: {
          title: `Pickup Alert • ${group.title}`,
          body: `Adhyay ${a.adhyayNumber} has not been accepted yet. Tap to pick up and continue the Sakhali Parayan!`,
        },
        data: {
          type: "FLOATING_PICKUP",
          groupId: doc.id,
          adhyayNumber: String(a.adhyayNumber),
        },
      });
      a.notifiedEscalation = true;
    }

    await doc.ref.update({ assignments: group.assignments });
  }
});
