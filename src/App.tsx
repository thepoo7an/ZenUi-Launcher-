import React, { useEffect } from 'react';
import { FocusProvider, useFocusActions } from './state/FocusContext';
import { IosBackdrop } from './components/IosBackdrop';
import { IosStatusBar } from './components/IosStatusBar';
import { HomeScreen } from './screens/HomeScreen';
import { IosFocusSheet } from './components/IosFocusSheet';
import { IosLockScreen } from './components/IosLockScreen';
import { IosSpotlightModal } from './components/IosSpotlightModal';
import { IosAppPreviewModal, IosMindfulPause } from './components/IosMindfulPause';

const IosFocusRoot: React.FC = () => {
  const {
    activeProfile,
    isTorchOn,
    isFocusSheetOpen,
    isLockScreenOpen,
    isSpotlightOpen,
    mindfulGateApp,
    activeAppPreview,
    closeFocusSheet,
    unlockScreen,
    closeSpotlight,
    dismissMindfulGate,
    dismissAppPreview
  } = useFocusActions();

  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key !== 'Escape') return;
      if (mindfulGateApp) dismissMindfulGate();
      else if (activeAppPreview) dismissAppPreview();
      else if (isFocusSheetOpen) closeFocusSheet();
      else if (isSpotlightOpen) closeSpotlight();
      else if (isLockScreenOpen) unlockScreen();
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [
    mindfulGateApp,
    activeAppPreview,
    isFocusSheetOpen,
    isSpotlightOpen,
    isLockScreenOpen,
    dismissMindfulGate,
    dismissAppPreview,
    closeFocusSheet,
    closeSpotlight,
    unlockScreen
  ]);

  return (
    <div className="relative h-[100dvh] w-screen overflow-hidden">
      <IosBackdrop profileId={activeProfile} dimmed={isLockScreenOpen} />

      {isTorchOn && (
        <div
          aria-hidden="true"
          className="pointer-events-none fixed inset-0 z-50"
          style={{ boxShadow: 'inset 0 0 38px rgba(255, 240, 200, 0.42)' }}
        />
      )}

      <div className="relative z-10 flex h-full w-full flex-col">
        <IosStatusBar />
        <main className="min-h-0 flex-1">
          <HomeScreen />
        </main>
      </div>

      <IosLockScreen />
      <IosFocusSheet />
      <IosSpotlightModal />
      <IosMindfulPause />
      <IosAppPreviewModal />
    </div>
  );
};

export function App() {
  return (
    <FocusProvider>
      <IosFocusRoot />
    </FocusProvider>
  );
}

export default App;
