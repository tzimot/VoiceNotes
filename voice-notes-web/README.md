# Voice Notes Web

Frontend for the Voice Notes project, built with Next.js 15, Tailwind CSS, and shadcn/ui.

## Features
- Real-time voice-to-text transcription using Web Audio API and AudioWorklet.
- Secure HTTP-only cookie-based authentication.
- Note management (List, View, Rename, Delete).
- Responsive design.

## Setup
1. Install dependencies: `pnpm install`
2. Configure environment: `cp .env.example .env.local`
3. Run development server: `pnpm dev`

## Commands
- `pnpm dev`: Start dev server
- `pnpm build`: Build for production
- `pnpm lint`: Run ESLint
- `pnpm test`: Run unit tests with Jest
- `pnpm e2e`: Run E2E tests with Playwright
- `pnpm check`: Run Type checking
