import { zodResolver } from '@hookform/resolvers/zod'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { AlertCircle, CheckCircle2, Loader2 } from 'lucide-react'
import { useEffect, useState } from 'react'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'
import { userService } from '@/services/userService'

const profileSchema = z.object({
  fullName: z.string().max(255, 'Full name must not exceed 255 characters').optional(),
  phone: z.string().max(50, 'Phone number must not exceed 50 characters').optional(),
  location: z.string().max(255, 'Location must not exceed 255 characters').optional(),
  bio: z.string().max(2000, 'Bio must not exceed 2000 characters').optional(),
  avatarUrl: z.string().max(1000, 'Avatar URL must not exceed 1000 characters').optional(),
})

type ProfileFormValues = z.infer<typeof profileSchema>

export function ProfileSettingsPage() {
  const queryClient = useQueryClient()
  const [savedNotice, setSavedNotice] = useState(false)

  const { data: profile, isLoading, isError, error } = useQuery({
    queryKey: ['users', 'me'],
    queryFn: () => userService.getMyProfile(),
  })

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isDirty },
  } = useForm<ProfileFormValues>({
    resolver: zodResolver(profileSchema),
  })

  useEffect(() => {
    if (profile) {
      reset({
        fullName: profile.fullName ?? '',
        phone: profile.phone ?? '',
        location: profile.location ?? '',
        bio: profile.bio ?? '',
        avatarUrl: profile.avatarUrl ?? '',
      })
    }
  }, [profile, reset])

  const mutation = useMutation({
    mutationFn: (values: ProfileFormValues) => userService.updateMyProfile(values),
    onSuccess: (updated) => {
      queryClient.setQueryData(['users', 'me'], updated)
      setSavedNotice(true)
      setTimeout(() => setSavedNotice(false), 3000)
    },
  })

  if (isLoading) {
    return (
      <div className="mx-auto flex max-w-3xl items-center justify-center px-4 py-16">
        <Loader2 className="h-6 w-6 animate-spin text-slate-600" />
        <span className="ml-2 text-sm text-slate-600">Loading profile...</span>
      </div>
    )
  }

  if (isError) {
    const errorMessage =
      (error as { response?: { data?: { message?: string } } })?.response?.data?.message ||
      'Unable to load your profile.'
    return (
      <div className="mx-auto max-w-3xl px-4 py-12">
        <div className="flex items-start gap-3 rounded-xl border border-red-200 bg-red-50 p-4 text-red-900">
          <AlertCircle className="mt-0.5 h-5 w-5 shrink-0" />
          <div>
            <h2 className="font-semibold">Profile Unavailable</h2>
            <p className="mt-1 text-sm">{errorMessage}</p>
          </div>
        </div>
      </div>
    )
  }

  return (
    <div className="mx-auto max-w-3xl px-4 py-10 sm:px-6 lg:px-8">
      <div className="mb-6">
        <h1 className="text-2xl font-bold tracking-tight text-slate-900">Profile Settings</h1>
        <p className="mt-1 text-sm text-slate-600">
          Manage your marketplace contact details. Email and password are managed by Clerk.
        </p>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Account &amp; Profile</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="mb-6 grid gap-4 rounded-lg border border-slate-200 bg-slate-50 p-4 sm:grid-cols-3 text-sm">
            <div>
              <span className="text-slate-500">Email</span>
              <p className="font-medium text-slate-900 truncate">{profile?.email || 'Synced via Clerk'}</p>
            </div>
            <div>
              <span className="text-slate-500">Role</span>
              <p className="font-medium text-slate-900">{profile?.role}</p>
            </div>
            <div>
              <span className="text-slate-500">Status</span>
              <p className="font-medium text-slate-900">{profile?.status}</p>
            </div>
          </div>

          <form onSubmit={handleSubmit((values) => mutation.mutate(values))} className="space-y-4">
            <div>
              <label htmlFor="fullName" className="block text-sm font-medium text-slate-700">
                Full Name
              </label>
              <input
                id="fullName"
                type="text"
                {...register('fullName')}
                className="mt-1 block w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-blue-600 focus:outline-none"
                placeholder="Nguyen Van A"
              />
              {errors.fullName && <p className="mt-1 text-xs text-red-600">{errors.fullName.message}</p>}
            </div>

            <div className="grid gap-4 sm:grid-cols-2">
              <div>
                <label htmlFor="phone" className="block text-sm font-medium text-slate-700">
                  Phone Number
                </label>
                <input
                  id="phone"
                  type="text"
                  {...register('phone')}
                  className="mt-1 block w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-blue-600 focus:outline-none"
                  placeholder="0901234567"
                />
                {errors.phone && <p className="mt-1 text-xs text-red-600">{errors.phone.message}</p>}
              </div>

              <div>
                <label htmlFor="location" className="block text-sm font-medium text-slate-700">
                  Location
                </label>
                <input
                  id="location"
                  type="text"
                  {...register('location')}
                  className="mt-1 block w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-blue-600 focus:outline-none"
                  placeholder="Ho Chi Minh City"
                />
                {errors.location && <p className="mt-1 text-xs text-red-600">{errors.location.message}</p>}
              </div>
            </div>

            <div>
              <label htmlFor="avatarUrl" className="block text-sm font-medium text-slate-700">
                Avatar URL
              </label>
              <input
                id="avatarUrl"
                type="text"
                {...register('avatarUrl')}
                className="mt-1 block w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-blue-600 focus:outline-none"
                placeholder="https://..."
              />
              {errors.avatarUrl && <p className="mt-1 text-xs text-red-600">{errors.avatarUrl.message}</p>}
            </div>

            <div>
              <label htmlFor="bio" className="block text-sm font-medium text-slate-700">
                Bio
              </label>
              <textarea
                id="bio"
                rows={4}
                {...register('bio')}
                className="mt-1 block w-full rounded-lg border border-slate-300 px-3 py-2 text-sm focus:border-blue-600 focus:outline-none"
                placeholder="Tell buyers or sellers a bit about yourself..."
              />
              {errors.bio && <p className="mt-1 text-xs text-red-600">{errors.bio.message}</p>}
            </div>

            {savedNotice && (
              <div className="flex items-center gap-2 rounded-lg bg-emerald-50 px-3 py-2 text-sm text-emerald-800 border border-emerald-200">
                <CheckCircle2 className="h-4 w-4" />
                Profile updated successfully.
              </div>
            )}

            {mutation.isError && (
              <div className="flex items-center gap-2 rounded-lg bg-red-50 px-3 py-2 text-sm text-red-800 border border-red-200">
                <AlertCircle className="h-4 w-4" />
                Failed to update profile. Please try again.
              </div>
            )}

            <div className="flex justify-end">
              <Button type="submit" variant="primary" disabled={mutation.isPending || !isDirty}>
                {mutation.isPending ? 'Saving...' : 'Save Changes'}
              </Button>
            </div>
          </form>
        </CardContent>
      </Card>
    </div>
  )
}

