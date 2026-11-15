let client
export async function firebaseClient() {
 if (!client) client = (async () => {
  const config = { apiKey: import.meta.env.VITE_FIREBASE_API_KEY, authDomain: import.meta.env.VITE_FIREBASE_AUTH_DOMAIN, projectId: import.meta.env.VITE_FIREBASE_PROJECT_ID, appId: import.meta.env.VITE_FIREBASE_APP_ID }
  if (Object.values(config).some(v => !v)) throw new Error('Configure frontend/.env.local using .env.example, then restart Vite or rebuild.')
  const appUrl = 'https://www.gstatic.com/firebasejs/12.5.0/firebase-app.js'
  const authUrl = 'https://www.gstatic.com/firebasejs/12.5.0/firebase-auth.js'
  const [appSdk, authSdk] = await Promise.all([import(/* @vite-ignore */ appUrl), import(/* @vite-ignore */ authUrl)])
  const auth = authSdk.getAuth(appSdk.initializeApp(config))
  await auth.authStateReady()
  return { auth, ...authSdk }
 })().catch(e => { client = null; throw e })
 return client
}

