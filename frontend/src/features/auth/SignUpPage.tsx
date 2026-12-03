import { SignUp } from '@clerk/react'
import { useClerkEnabled } from '@/app/providers/clerk-context'

export function SignUpPage() {
  const clerkEnabled = useClerkEnabled()

  if (!clerkEnabled) {
    return (
      <div className="mx-auto max-w-md px-4 py-16 text-center">
        <h1 className="text-2xl font-bold text-slate-900">Sign Up</h1>
        <p className="mt-2 text-sm text-slate-600">
          Configure <code className="font-mono">VITE_CLERK_PUBLISHABLE_KEY</code> in your environment to enable Clerk Sign Up.
        </p>
      </div>
    )
  }

  return (
    <div className="flex min-h-[70vh] flex-col items-center justify-center px-4 py-12">
      <div className="mb-6 text-center">
        <h1 className="text-2xl font-bold tracking-tight text-slate-900">Create your AutoVault account</h1>
        <p className="mt-1 text-sm text-slate-600">Buy and sell verified vehicles with confidence.</p>
      </div>
      <SignUp routing="path" path="/sign-up" signInUrl="/sign-in" />
    </div>
  )
}

