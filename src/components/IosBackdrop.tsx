import React from 'react';
import { FocusProfileId } from '../types/iosFocus';

const PROFILE_PALETTES: Record<
  FocusProfileId,
  { base: string; orbTopRight: string; orbBottomLeft: string; arcHighlight: string }
> = {
  // Matches iOS 26 Clear Home Screen (iOS-26-home-screen-clear-style_c78a639b.jpg)
  deep_work: {
    base: 'linear-gradient(168deg, #62a7b4 0%, #2a6ea3 38%, #0d3a68 72%, #245f8c 100%)',
    orbTopRight: 'radial-gradient(circle at 74% 24%, #0d3f7c 0%, #1d5d9e 42%, transparent 72%)',
    orbBottomLeft: 'radial-gradient(circle at 22% 72%, #72cab9 0%, #3d9898 46%, transparent 74%)',
    arcHighlight: 'rgba(186, 238, 255, 0.34)'
  },
  // Matches Sunrise Peach/Teal iOS 26 Lock Screen (images_4079a706.jpeg)
  mindfulness: {
    base: 'linear-gradient(168deg, #f3a683 0%, #c48b7e 34%, #256f7f 72%, #0d3544 100%)',
    orbTopRight: 'radial-gradient(circle at 76% 24%, #f7d794 0%, #e17055 44%, transparent 72%)',
    orbBottomLeft: 'radial-gradient(circle at 24% 76%, #1abc9c 0%, #165f70 48%, transparent 75%)',
    arcHighlight: 'rgba(255, 224, 198, 0.36)'
  },
  // Matches Deep Ocean & Sand iOS 26 Glass (images__1__5067ca89.jpeg left)
  sleep: {
    base: 'linear-gradient(168deg, #1b3159 0%, #0d1b38 48%, #213756 80%, #3a4c61 100%)',
    orbTopRight: 'radial-gradient(circle at 74% 24%, #294c8a 0%, #14274e 46%, transparent 72%)',
    orbBottomLeft: 'radial-gradient(circle at 24% 74%, #c2a878 0%, #5a5b6a 44%, transparent 74%)',
    arcHighlight: 'rgba(173, 198, 255, 0.26)'
  },
  personal: {
    base: 'linear-gradient(168deg, #4b86a8 0%, #244b74 44%, #172d4d 78%, #2d5e7a 100%)',
    orbTopRight: 'radial-gradient(circle at 74% 24%, #82b5d1 0%, #2b5a84 44%, transparent 72%)',
    orbBottomLeft: 'radial-gradient(circle at 24% 74%, #6cb3a4 0%, #255863 46%, transparent 74%)',
    arcHighlight: 'rgba(210, 236, 255, 0.30)'
  },
  off: {
    base: 'linear-gradient(168deg, #62a7b4 0%, #2a6ea3 38%, #0d3a68 72%, #245f8c 100%)',
    orbTopRight: 'radial-gradient(circle at 74% 24%, #0d3f7c 0%, #1d5d9e 42%, transparent 72%)',
    orbBottomLeft: 'radial-gradient(circle at 22% 72%, #72cab9 0%, #3d9898 46%, transparent 74%)',
    arcHighlight: 'rgba(186, 238, 255, 0.34)'
  }
};

export const IosBackdrop: React.FC<{ profileId: keyof typeof PROFILE_PALETTES; dimmed?: boolean }> =
  React.memo(({ profileId, dimmed = false }) => {
    const palette = PROFILE_PALETTES[profileId];

    return (
      <div
        aria-hidden="true"
        className="pointer-events-none fixed inset-0 z-0 overflow-hidden"
        style={{ background: palette.base, transform: 'translateZ(0)' }}
      >
        <div
          className="absolute inset-0"
          style={{ background: palette.orbTopRight }}
        />
        <div
          className="absolute inset-0"
          style={{ background: palette.orbBottomLeft }}
        />

        {/* Crisp static SVG glass curvature echoing iOS 26 curved glass layers with zero blur cost */}
        <svg
          className="absolute inset-0 h-full w-full"
          viewBox="0 0 430 932"
          preserveAspectRatio="xMidYMid slice"
          fill="none"
        >
          <path
            d="M205 -40 C130 165, 165 405, 340 535 C415 590, 460 560, 470 480 L470 -40 Z"
            fill="rgba(7, 45, 92, 0.36)"
            stroke={palette.arcHighlight}
            strokeWidth="1.5"
          />
          <path
            d="M-30 285 C135 280, 275 435, 345 645 C390 780, 315 920, 175 960 L-30 960 Z"
            fill="rgba(122, 214, 198, 0.22)"
            stroke="rgba(255, 255, 255, 0.28)"
            strokeWidth="1.25"
          />
          <path
            d="M460 390 C320 510, 240 695, 245 960 L460 960 Z"
            fill="rgba(16, 62, 110, 0.26)"
            stroke="rgba(255, 255, 255, 0.18)"
            strokeWidth="1"
          />
        </svg>

        {dimmed && <div className="absolute inset-0 bg-black/25" />}
      </div>
    );
  });

IosBackdrop.displayName = 'IosBackdrop';
