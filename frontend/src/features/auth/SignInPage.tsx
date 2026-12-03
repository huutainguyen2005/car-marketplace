import { SignIn } from '@clerk/react'
import { useClerkEnabled } from '@/app/providers/clerk-context'

export function SignInPage() {
  const clerkEnabled = useClerkEnabled()

  if (!clerkEnabled) {
    return (
      <div className="mx-auto max-w-md px-4 py-16 text-center">
        <h1 className="text-2xl font-bold text-slate-900">Sign In</h1>
        <p className="mt-2 text-sm text-slate-600">
          Configure <code className="font-mono">VITE_CLERK_PUBLISHABLE_KEY</code> in your environment to enable Clerk Sign In.
        </p>
      </div>
    )
  }

  return (
    <div className="flex min-h-[70vh] flex-col items-center justify-center px-4 py-12">
      <div className="mb-6 text-center">
        <h1 className="text-2xl font-bold tracking-tight text-slate-900">Welcome back to AutoVault</h1>
        <p className="mt-1 text-sm text-slate-600">Sign in to manage your listings, favorites, and inquiries.</p>
      </div>
      <SignIn routing="path" path="/sign-in" signUpUrl="/sign-up" />
    </div>
  )
}

