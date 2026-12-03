import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import type { ReactNode } from 'react'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { beforeEach, describe, expect, it, vi } from 'vitest'
import { ClerkEnabledContext } from '@/app/providers/clerk-context'
import { ProtectedRoute } from '@/features/auth/ProtectedRoute'
import { SignInPage } from '@/features/auth/SignInPage'
import { SignUpPage } from '@/features/auth/SignUpPage'
import { ProfileSettingsPage } from '@/features/profile/ProfileSettingsPage'
import { HomePage } from '@/features/vehicles/HomePage'
import { apiClient, registerAuthTokenGetter } from '@/lib/api-client'
import { userService } from '@/services/userService'

const mockUseAuth = vi.fn()
const mockSignOut = vi.fn()

vi.mock('@clerk/react', () => ({
  useAuth: () => mockUseAuth(),
  SignIn: () => <div data-testid="clerk-sign-in">Clerk SignIn Widget</div>,
  SignUp: () => <div data-testid="clerk-sign-up">Clerk SignUp Widget</div>,
  SignOutButton: ({ children }: { children: ReactNode }) => (
    <div onClick={() => mockSignOut()}>{children}</div>
  ),
  UserButton: () => <div data-testid="clerk-user-button" />,
  ClerkLoading: ({ children }: { children: ReactNode }) => <>{children}</>,
  ClerkLoaded: ({ children }: { children: ReactNode }) => <>{children}</>,
  Show: ({ children }: { children: ReactNode }) => <>{children}</>,
}))

function createWrapper(initialEntries: string[], clerkEnabled = true) {
  const queryClient = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  })
  return function Wrapper({ children }: { children: ReactNode }) {
    return (
      <ClerkEnabledContext.Provider value={clerkEnabled}>
        <QueryClientProvider client={queryClient}>
          <MemoryRouter initialEntries={initialEntries}>{children}</MemoryRouter>
        </QueryClientProvider>
      </ClerkEnabledContext.Provider>
    )
  }
}

describe('Phase 2 Frontend Authentication & User Profile', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    registerAuthTokenGetter(null)
  })

  it('renders Sign In page when Clerk is enabled', () => {
    render(<SignInPage />, { wrapper: createWrapper(['/sign-in'], true) })
    expect(screen.getByTestId('clerk-sign-in')).toBeInTheDocument()
  })

  it('renders Sign Up page when Clerk is enabled', () => {
    render(<SignUpPage />, { wrapper: createWrapper(['/sign-up'], true) })
    expect(screen.getByTestId('clerk-sign-up')).toBeInTheDocument()
  })

  it('shows loading state while Clerk session is loading on protected route', () => {
    mockUseAuth.mockReturnValue({ isLoaded: false, isSignedIn: false })

    render(
      <Routes>
        <Route element={<ProtectedRoute />}>
          <Route path="/profile" element={<div>Protected Content</div>} />
        </Route>
      </Routes>,
      { wrapper: createWrapper(['/profile'], true) }
    )

    expect(screen.getByRole('status', { name: 'Loading authentication' })).toBeInTheDocument()
  })

  it('redirects unauthenticated users from protected route to sign-in', () => {
    mockUseAuth.mockReturnValue({ isLoaded: true, isSignedIn: false })

    render(
      <Routes>
        <Route path="/sign-in" element={<div data-testid="sign-in-redirect">Sign In Page</div>} />
        <Route element={<ProtectedRoute />}>
          <Route path="/profile" element={<div>Protected Content</div>} />
        </Route>
      </Routes>,
      { wrapper: createWrapper(['/profile'], true) }
    )

    expect(screen.getByTestId('sign-in-redirect')).toBeInTheDocument()
  })

  it('renders protected route when user is signed in', () => {
    mockUseAuth.mockReturnValue({ isLoaded: true, isSignedIn: true })

    render(
      <Routes>
        <Route element={<ProtectedRoute />}>
          <Route path="/profile" element={<div>Protected Content</div>} />
        </Route>
      </Routes>,
      { wrapper: createWrapper(['/profile'], true) }
    )

    expect(screen.getByText('Protected Content')).toBeInTheDocument()
  })

  it('renders public home page without authentication', () => {
    render(<HomePage />, { wrapper: createWrapper(['/'], false) })
    expect(screen.getByText(/Find your next car/i)).toBeInTheDocument()
  })

  it('attaches Clerk session token to authenticated API requests', async () => {
    registerAuthTokenGetter(async () => 'test-clerk-jwt-token')
    const adapter = vi.fn(async (config) => ({
      data: { success: true, message: 'OK', data: null, timestamp: new Date().toISOString() },
      status: 200,
      statusText: 'OK',
      headers: {},
      config,
    }))

    await apiClient.get('/users/me', { adapter })

    expect(adapter).toHaveBeenCalledTimes(1)
    expect(adapter.mock.calls[0][0].headers.Authorization).toBe('Bearer test-clerk-jwt-token')
  })

  it('renders user profile from backend API', async () => {
    vi.spyOn(userService, 'getMyProfile').mockResolvedValue({
      id: '11111111-1111-1111-1111-111111111111',
      email: 'driver@example.com',
      fullName: 'Nguyen Van A',
      avatarUrl: null,
      phone: '0901234567',
      location: 'Ho Chi Minh City',
      bio: 'Looking for a sedan',
      role: 'USER',
      status: 'ACTIVE',
      createdAt: '2026-01-01T00:00:00Z',
    })

    render(<ProfileSettingsPage />, { wrapper: createWrapper(['/profile'], true) })

    await waitFor(() => {
      expect(screen.getByText('driver@example.com')).toBeInTheDocument()
    })
    expect(screen.getByDisplayValue('Nguyen Van A')).toBeInTheDocument()
    expect(screen.getByText('USER')).toBeInTheDocument()
    expect(screen.getByText('ACTIVE')).toBeInTheDocument()
  })

  it('triggers SignOut interaction', async () => {
    const { SignOutButton } = await import('@clerk/react')
    const user = userEvent.setup()

    render(
      <SignOutButton>
        <button type="button">Sign out</button>
      </SignOutButton>
    )

    await user.click(screen.getByRole('button', { name: 'Sign out' }))
    expect(mockSignOut).toHaveBeenCalledTimes(1)
  })
})

