import { NextResponse } from 'next/server'
import type { NextRequest } from 'next/server'

export function middleware(request: NextRequest) {
  const accessToken = request.cookies.get('access_token')?.value
  const refreshToken = request.cookies.get('refresh_token')?.value

  // Check if trying to access protected routes
  if (request.nextUrl.pathname.startsWith('/notes') || request.nextUrl.pathname.startsWith('/record')) {
    if (!accessToken && !refreshToken) {
      return NextResponse.redirect(new URL('/login', request.url))
    }
  }

  // Redirect to app if already authenticated and trying to access auth pages
  if (request.nextUrl.pathname === '/login' || request.nextUrl.pathname === '/register') {
    if (accessToken || refreshToken) {
      return NextResponse.redirect(new URL('/notes', request.url))
    }
  }

  return NextResponse.next()
}

export const config = {
  matcher: ['/notes/:path*', '/record/:path*', '/login', '/register'],
}