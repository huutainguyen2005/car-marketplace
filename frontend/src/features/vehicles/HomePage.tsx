import { Search, ShieldCheck, Sparkles } from 'lucide-react'
import { Link } from 'react-router-dom'
import { Button } from '@/components/ui/button'
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card'

export function HomePage() {
  return (
    <div>
      <section className="border-b border-slate-200 bg-white">
        <div className="mx-auto max-w-7xl px-4 py-16 sm:px-6 lg:px-8 lg:py-24">
          <div className="max-w-2xl">
            <p className="text-xs font-semibold uppercase tracking-widest text-blue-700">
              Verified Automotive Marketplace
            </p>
            <h1 className="mt-3 text-4xl font-bold tracking-tight text-slate-900 sm:text-5xl">
              Find your next car with transparent pricing and verified sellers.
            </h1>
            <p className="mt-4 text-lg text-slate-600">
              Discover new and pre-owned vehicles across Vietnam, compare specifications, and connect directly with sellers.
            </p>
            <div className="mt-8 flex flex-wrap gap-3">
              <Link to="/search">
                <Button variant="primary" size="lg">
                  <Search className="h-4 w-4" />
                  Browse Vehicles
                </Button>
              </Link>
              <Link to="/listings/new">
                <Button variant="outline" size="lg">
                  Sell Your Car
                </Button>
              </Link>
            </div>
          </div>
        </div>
      </section>

      <section className="mx-auto max-w-7xl px-4 py-12 sm:px-6 lg:px-8">
        <div className="grid gap-6 md:grid-cols-3">
          <Card>
            <CardHeader>
              <ShieldCheck className="h-6 w-6 text-blue-700" />
              <CardTitle className="mt-2">Moderated Listings</CardTitle>
            </CardHeader>
            <CardContent className="text-sm text-slate-600">
              Every listing goes through moderation before publication to ensure accurate vehicle details.
            </CardContent>
          </Card>
          <Card>
            <CardHeader>
              <Search className="h-6 w-6 text-blue-700" />
              <CardTitle className="mt-2">Precision Filtering</CardTitle>
            </CardHeader>
            <CardContent className="text-sm text-slate-600">
              Filter by brand, model, year, mileage, transmission, fuel type, and province.
            </CardContent>
          </Card>
          <Card>
            <CardHeader>
              <Sparkles className="h-6 w-6 text-blue-700" />
              <CardTitle className="mt-2">Direct Inquiries</CardTitle>
            </CardHeader>
            <CardContent className="text-sm text-slate-600">
              Reach sellers directly on active listings and track every inquiry from your dashboard.
            </CardContent>
          </Card>
        </div>
      </section>
    </div>
  )
}

