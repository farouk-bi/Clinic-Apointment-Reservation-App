const functions = require("firebase-functions");
const admin = require("firebase-admin");
admin.initializeApp();

exports.sendAppointmentNotification = functions.firestore
    .document("appointments/{appointmentId}")
    .onCreate(async (snap, context) => {
      const appointment = snap.data();

      // Get the patient and doctor documents
      const patientDoc = await admin.firestore().collection("patients").doc(appointment.patientId).get();
      const doctorDoc = await admin.firestore().collection("doctors").doc(appointment.doctorId).get();

      const patient = patientDoc.data();
      const doctor = doctorDoc.data();

      // Get the FCM tokens
      const patientToken = patient.fcmToken;
      const doctorToken = doctor.fcmToken;

      // Notification payloads
      const patientPayload = {
        notification: {
          title: "Appointment Confirmed!",
          body: `Your appointment with ${appointment.doctorName} on ${appointment.date} at ${appointment.time} is confirmed.`,
        },
      };

      const doctorPayload = {
        notification: {
          title: "New Appointment!",
          body: `You have a new appointment with ${appointment.patientName} on ${appointment.date} at ${appointment.time}.`,
        },
      };

      // Send notifications
      if (patientToken) {
        await admin.messaging().sendToDevice(patientToken, patientPayload);
      }
      if (doctorToken) {
        await admin.messaging().sendToDevice(doctorToken, doctorPayload);
      }
    });
