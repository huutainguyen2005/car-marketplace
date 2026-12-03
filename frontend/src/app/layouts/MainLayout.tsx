import { ClerkLoaded, ClerkLoading, Show, SignOutButton, UserButton } from '@clerk/react'
import { Car, Heart, LogOut, PlusCircle, Search, Settings } from 'lucide-react'
import { Link, Outlet } from 'react-router-dom'
import { useClerkEnabled } from '@/app/providers/clerk-context'
import { Button } from '@/components/ui/button'

function AuthNavControls() {
  const clerkEnabled = useClerkEnabled()

  if (!clerkEnabled) {
    return (
      <span className="rounded-md bg-amber-50 px-2.5 py-1 text-xs font-medium text-amber-800 border border-amber-200">
        Clerk key not configured
      </span>
    )
  }

  return (
    <>
      <ClerkLoading>
        <span className="text-xs text-slate-500">Loading session...</span>
      </ClerkLoading>
      <ClerkLoaded>
        <Show when="signed-out">
          <div className="flex items-center gap-2">
            <Link to="/sign-in">
              <Button variant="ghost" size="sm">
                Sign in
              </Button>
            </Link>
            <Link to="/sign-up">
              <Button variant="default" size="sm">
                Get started
              </Button>
            </Link>
          </div>
        </Show>
        <Show when="signed-in">
          <div className="flex items-center gap-3">
            <Link to="/favorites" className="text-slate-600 hover:text-slate-900" aria-label="Favorites">
              <Heart className="h-5 w-5" />
            </Link>
            <Link to="/profile" className="text-slate-600 hover:text-slate-900" aria-label="Profile Settings">
              <Settings className="h-5 w-5" />
            </Link>
            <Link to="/listings/new">
              <Button variant="primary" size="sm">
                <PlusCircle className="h-4 w-4" />
                Sell a Car
              </Button>
            </Link>
            <Link to="/dashboard">
              <Button variant="outline" size="sm">
                Dashboard
              </Button>
            </Link>
            <SignOutButton>
              <Button variant="ghost" size="sm" aria-label="Sign out">
                <LogOut className="h-4 w-4" />
                <span className="hidden sm:inline">Sign out</span>
              </Button>
            </SignOutButton>
            <UserButton />
          </div>
        </Show>
      </ClerkLoaded>
    </>
  )
}

export function MainLayout() {
  return (
    <div className="min-h-screen flex flex-col bg-slate-50 text-slate-900">
      <header className="sticky top-0 z-40 border-b border-slate-200 bg-white/95 backdrop-blur">
        <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4 sm:px-6 lg:px-8">
          <div className="flex items-center gap-8">
            <Link to="/" className="flex items-center gap-2.5 font-bold text-lg tracking-tight text-slate-900">
              <span className="flex h-9 w-9 items-center justify-center rounded-lg bg-slate-900 text-white">
                <Car className="h-5 w-5" />
              </span>
              <span>AutoVault</span>
            </Link>
            <nav className="hidden md:flex items-center gap-6 text-sm font-medium text-slate-600">
              <Link to="/search" className="flex items-center gap-1.5 hover:text-slate-900 transition-colors">
                <Search className="h-4 w-4" />
                Browse Cars
              </Link>
            </nav>
          </div>

          <div className="flex items-center gap-3">
            <AuthNavControls />
          </div>
        </div>
      </header>

      <main className="flex-1">
        <Outlet />
      </main>

      <footer className="border-t border-slate-200 bg-white py-8 text-sm text-slate-500">
        <div className="mx-auto flex max-w-7xl flex-col items-center justify-between gap-4 px-4 sm:flex-row sm:px-6 lg:px-8">
          <p className="font-medium text-slate-700">AutoVault — Car Marketplace Platform</p>
          <p>Built with Java 21, Spring Boot, PostgreSQL, React &amp; Clerk</p>
        </div>
      </footer>
    </div>
  )
}
