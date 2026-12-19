import { initializeApp } from 'firebase/app';
import { getAuth, GoogleAuthProvider } from 'firebase/auth';
import { getFirestore } from 'firebase/firestore';

const firebaseConfig = {
  apiKey: 'AIzaSyCVAu6UwIrckHA1v08rgheUvCTi1ZmNK6M',
  authDomain: 'solvereel.firebaseapp.com',
  projectId: 'solvereel',
  storageBucket: 'solvereel.firebasestorage.app',
  messagingSenderId: '1083480913984',
  appId: '1:1083480913984:web:5da678ce695bb1f43287a5',
};

export const FIRESTORE_DATABASE_ID =
  'ai-studio-android-solveree-2fb9df16-d0f2-479c-a41a-6675efc55994';

export const firebaseApp = initializeApp(firebaseConfig);
export const auth = getAuth(firebaseApp);
export const googleProvider = new GoogleAuthProvider();
googleProvider.setCustomParameters({ prompt: 'select_account' });

export const db = getFirestore(firebaseApp, FIRESTORE_DATABASE_ID);
