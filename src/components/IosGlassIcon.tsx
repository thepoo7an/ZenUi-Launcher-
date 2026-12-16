import React from 'react';
import {
  BookOpen,
  Compass,
  FolderClosed,
  Headphones,
  MapPin,
  MessageCircle,
  MessageSquare,
  Moon,
  Music2,
  Phone,
  Play,
  Radio,
  Settings,
  StickyNote,
  User,
  Wind
} from 'lucide-react';
import { IosAppItem, IosIconKey } from '../types/iosFocus';

function renderClearGlyph(iconKey: IosIconKey, now: Date) {
  switch (iconKey) {
    case 'focus':
      return <Moon size={28} className="fill-white/95 text-white" strokeWidth={1.6} />;
    case 'breathe':
      return <Wind size={28} className="text-white" strokeWidth={1.9} />;
    case 'clock': {
      const hours = now.getHours() % 12;
      const minutes = now.getMinutes();
      const hourAngle = hours * 30 + minutes * 0.5;
      const minAngle = minutes * 6;
      return (
        <svg viewBox="0 0 44 44" className="h-10 w-10 text-white" aria-hidden="true">
          <circle
            cx="22"
            cy="22"
            r="17"
            fill="rgba(255,255,255,0.14)"
            stroke="rgba(255,255,255,0.65)"
            strokeWidth="1.2"
          />
          <text x="22" y="10.5" textAnchor="middle" fontSize="5.2" fill="white" fontWeight="600">
            12
          </text>
          <text x="35" y="24" textAnchor="middle" fontSize="5.2" fill="white" fontWeight="600">
            3
          </text>
          <text x="22" y="36.5" textAnchor="middle" fontSize="5.2" fill="white" fontWeight="600">
            6
          </text>
          <text x="9" y="24" textAnchor="middle" fontSize="5.2" fill="white" fontWeight="600">
            9
          </text>
          <line
            x1="22"
            y1="22"
            x2="22"
            y2="13.5"
            stroke="white"
            strokeWidth="2"
            strokeLinecap="round"
            transform={`rotate(${hourAngle} 22 22)`}
          />
          <line
            x1="22"
            y1="22"
            x2="22"
            y2="9.5"
            stroke="white"
            strokeWidth="1.4"
            strokeLinecap="round"
            transform={`rotate(${minAngle} 22 22)`}
          />
          <circle cx="22" cy="22" r="1.8" fill="white" />
        </svg>
      );
    }
    case 'calendar': {
      const weekday = now.toLocaleDateString([], { weekday: 'short' }).toUpperCase();
      const day = now.getDate();
      return (
        <div className="flex flex-col items-center leading-none text-white">
          <span className="text-[9px] font-bold tracking-wider opacity-85">{weekday}</span>
          <span className="tabular-nums-ios mt-0.5 text-[22px] font-semibold">{day}</span>
        </div>
      );
    }
    case 'notes':
      return <StickyNote size={27} className="text-white" strokeWidth={1.85} />;
    case 'contacts':
      return <User size={28} className="fill-white/85 text-white" strokeWidth={1.7} />;
    case 'whatsapp':
      return <MessageCircle size={28} className="text-white" strokeWidth={2} />;
    case 'youtube':
      return (
        <div className="flex h-7 w-10 items-center justify-center rounded-lg bg-white/90 text-[#0d3b66]">
          <Play size={15} className="ml-0.5 fill-current" />
        </div>
      );
    case 'signal':
      return (
        <MessageCircle
          size={28}
          className="fill-white/25 text-white"
          strokeWidth={1.8}
          strokeDasharray="3 2"
        />
      );
    case 'slack':
      return (
        <svg viewBox="0 0 32 32" className="h-7 w-7 fill-white" aria-hidden="true">
          <rect x="6" y="13" width="8" height="3.2" rx="1.6" />
          <rect x="18" y="15.8" width="8" height="3.2" rx="1.6" />
          <rect x="13" y="18" width="3.2" height="8" rx="1.6" />
          <rect x="15.8" y="6" width="3.2" height="8" rx="1.6" />
          <circle cx="11.5" cy="9.5" r="2.2" />
          <circle cx="22.5" cy="11.5" r="2.2" />
          <circle cx="9.5" cy="20.5" r="2.2" />
          <circle cx="20.5" cy="22.5" r="2.2" />
        </svg>
      );
    case 'books':
      return <BookOpen size={27} className="fill-white/25 text-white" strokeWidth={1.8} />;
    case 'dropbox':
      return <FolderClosed size={27} className="fill-white/25 text-white" strokeWidth={1.8} />;
    case 'maps':
      return <MapPin size={27} className="fill-white/30 text-white" strokeWidth={1.9} />;
    case 'music':
      return <Music2 size={27} className="text-white" strokeWidth={2.1} />;
    case 'podcasts':
      return <Radio size={27} className="text-white" strokeWidth={1.9} />;
    case 'appstore':
      return (
        <svg viewBox="0 0 32 32" className="h-8 w-8 stroke-white" fill="none" strokeWidth="2.3" strokeLinecap="round" aria-hidden="true">
          <path d="M16 7 L9.5 23" />
          <path d="M16 7 L22.5 23" />
          <path d="M7.5 19 H24.5" />
        </svg>
      );
    case 'phone':
      return <Phone size={26} className="fill-white/90 text-white" strokeWidth={1.7} />;
    case 'messages':
      return <MessageSquare size={26} className="fill-white/90 text-white" strokeWidth={1.7} />;
    case 'safari':
      return <Compass size={28} className="text-white" strokeWidth={1.85} />;
    case 'shazam':
      return <Headphones size={27} className="text-white" strokeWidth={1.9} />;
    case 'settings':
    default:
      return <Settings size={27} className="text-white" strokeWidth={1.85} />;
  }
}

export const IosGlassIcon: React.FC<{
  app: IosAppItem;
  silenced: boolean;
  hideLabel?: boolean;
  onPress: (app: IosAppItem) => void;
}> = React.memo(({ app, silenced, hideLabel = false, onPress }) => {
  const now = new Date();

  return (
    <button
      type="button"
      onClick={() => onPress(app)}
      className={`group flex cursor-pointer flex-col items-center gap-1.5 transition-opacity duration-200 focus-visible:outline-none ${
        silenced ? 'opacity-55' : 'opacity-100'
      }`}
    >
      <div className="ios-clear-squircle flex h-[60px] w-[60px] items-center justify-center sm:h-[64px] sm:w-[64px]">
        {renderClearGlyph(app.iconKey, now)}

        {app.badgeCount && app.badgeCount > 0 && !silenced && (
          <span className="tabular-nums-ios absolute -top-1.5 -right-1.5 flex h-[22px] min-w-[22px] items-center justify-center rounded-full bg-white/95 px-1.5 text-[11px] font-bold text-[#0c3158] shadow-md">
            {app.badgeCount}
          </span>
        )}
      </div>

      {!hideLabel && (
        <span
          className="max-w-[74px] truncate text-[11.5px] font-medium tracking-tight text-white/95"
          style={{ textShadow: '0 1px 4px rgba(0,0,0,0.45)' }}
        >
          {app.label}
        </span>
      )}
    </button>
  );
});

IosGlassIcon.displayName = 'IosGlassIcon';
