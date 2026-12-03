import { SignIn, SignUp } from '@clerk/react'
import { BrowserRouter, Route, Routes } from 'react-router-dom'
import { MainLayout } from '@/app/layouts/MainLayout'
import { useClerkEnabled } from '@/app/providers/clerk-context'
import { HomePage } from '@/features/vehicles/HomePage'

function PlaceholderPage({ title, description }: { title: string; description: string }) {
  return (
    <div className="mx-auto max-w-4xl px-4 py-12 sm:px-6 lg:px-8">
      <h1 className="text-2xl font-bold text-slate-900">{title}</h1>
      <p className="mt-2 text-slate-600">{description}</p>
    </div>
  )
}

function ClerkAuthRoute({ mode }: { mode: 'sign-in' | 'sign-up' }) {
  const clerkEnabled = useClerkEnabled()

  if (!clerkEnabled) {
    return (
      <PlaceholderPage
        title={mode === 'sign-in' ? 'Sign In' : 'Sign Up'}
        description="Configure VITE_CLERK_PUBLISHABLE_KEY in your environment to enable Clerk authentication."
      />
    )
  }

  return (
    <div className="flex justify-center py-12 px-4">
      {mode === 'sign-in' ? <SignIn routing="path" path="/sign-in" /> : <SignUp routing="path" path="/sign-up" />}
    </div>
  )
}

export function AppRouter() {
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<MainLayout />}>
          <Route path="/" element={<HomePage />} />
          <Route
            path="/search"
            element={<PlaceholderPage title="Search Vehicles" description="Vehicle search & filtering will be wired in Phase 4." />}
          />
          <Route path="/sign-in/*" element={<ClerkAuthRoute mode="sign-in" />} />
          <Route path="/sign-up/*" element={<ClerkAuthRoute mode="sign-up" />} />
          <Route
            path="/dashboard"
            element={<PlaceholderPage title="User Dashboard" description="User dashboard will be wired in Phase 5." />}
          />
          <Route
            path="/favorites"
            element={<PlaceholderPage title="Saved Favorites" description="Favorites will be wired in Phase 5." />}
          />
          <Route
            path="/listings/new"
            element={<PlaceholderPage title="Create Listing" description="Listing creation will be wired in Phase 3 & 7." />}
          />
          <Route
            path="*"
            element={<PlaceholderPage title="Page Not Found" description="The requested page could not be found." />}
          />
        </Route>
      </Routes>
    </BrowserRouter>
  )
}
