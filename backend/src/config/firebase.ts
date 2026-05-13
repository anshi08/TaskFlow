import admin from 'firebase-admin';

let firebaseApp: admin.app.App | null = null;

export function getFirebaseApp(): admin.app.App | null {
  if (firebaseApp) return firebaseApp;

  const { FIREBASE_PROJECT_ID, FIREBASE_CLIENT_EMAIL, FIREBASE_PRIVATE_KEY } = process.env;

  if (!FIREBASE_PROJECT_ID || !FIREBASE_CLIENT_EMAIL || !FIREBASE_PRIVATE_KEY) {
    console.warn('Firebase env vars not set — push notifications disabled');
    return null;
  }

  firebaseApp = admin.initializeApp({
    credential: admin.credential.cert({
      projectId: FIREBASE_PROJECT_ID,
      clientEmail: FIREBASE_CLIENT_EMAIL,
      privateKey: FIREBASE_PRIVATE_KEY.replace(/\\n/g, '\n'),
    }),
  });

  return firebaseApp;
}

export async function sendPushNotification(
  fcmToken: string,
  title: string,
  body: string
): Promise<boolean> {
  const app = getFirebaseApp();
  if (!app) return false;

  try {
    await admin.messaging(app).send({ token: fcmToken, notification: { title, body } });
    return true;
  } catch (err) {
    console.error('FCM send error:', err);
    return false;
  }
}
