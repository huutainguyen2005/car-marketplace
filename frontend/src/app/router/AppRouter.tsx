import { Loader2 } from 'lucide-react'
import { lazy, Suspense } from 'react'
import { BrowserRouter, Route, Routes } from 'react-router-dom'
import { MainLayout } from '@/app/layouts/MainLayout'
import { ProtectedRoute } from '@/features/auth/ProtectedRoute'

const HomePage = lazy(() =>
  import('@/features/vehicles/HomePage').then((m) => ({ default: m.HomePage }))
)
const SignInPage = lazy(() =>
  import('@/features/auth/SignInPage').then((m) => ({ default: m.SignInPage }))
)
const SignUpPage = lazy(() =>
  import('@/features/auth/SignUpPage').then((m) => ({ default: m.SignUpPage }))
)
const ProfileSettingsPage = lazy(() =>
  import('@/features/profile/ProfileSettingsPage').then((m) => ({ default: m.ProfileSettingsPage }))
)

function PageLoader() {
  return (
    <div className="flex min-h-[40vh] items-center justify-center" role="status" aria-label="Loading page">
      <Loader2 className="h-6 w-6 animate-spin text-slate-600" />
    </div>
  )
}

function PlaceholderPage({ title, description }: { title: string; description: string }) {
  return (
    <div className="mx-auto max-w-4xl px-4 py-12 sm:px-6 lg:px-8">
      <h1 className="text-2xl font-bold text-slate-900">{title}</h1>
      <p className="mt-2 text-slate-600">{description}</p>
    </div>
  )
}

export function AppRouter() {
  return (
    <BrowserRouter>
      <Suspense fallback={<PageLoader />}>
        <Routes>
          <Route element={<MainLayout />}>
            {/* Public routes */}
            <Route path="/" element={<HomePage />} />
            <Route
              path="/search"
              element={<PlaceholderPage title="Search Vehicles" description="Vehicle search & filtering will be wired in Phase 4." />}
            />
            <Route path="/sign-in/*" element={<SignInPage />} />
            <Route path="/sign-up/*" element={<SignUpPage />} />

            {/* Protected routes */}
            <Route element={<ProtectedRoute />}>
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
              <Route path="/profile" element={<ProfileSettingsPage />} />
            </Route>

            <Route
              path="*"
              element={<PlaceholderPage title="Page Not Found" description="The requested page could not be found." />}
            />
          </Route>
        </Routes>
      </Suspense>
    </BrowserRouter>
  )
}
