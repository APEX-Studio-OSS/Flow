'use client';

import { useEffect, useRef } from 'react';
import { Capacitor } from '@capacitor/core';
import { SystemBarScrim } from './overlay-provider';

export function KeyboardInsetManager() {
  const keyboardHeightRef = useRef(0);
  const keyboardVisibleRef = useRef(false);
  const navBarHeightRef = useRef(48); // default fallback
  const statusBarHeightRef = useRef(24); // default fallback
  const navBarLeftRef = useRef(0);
  const navBarRightRef = useRef(0);
  const maxWindowHeightRef = useRef(0);
  const isNativelyPaddedRef = useRef(false);

  useEffect(() => {
    if (typeof window === 'undefined') return;

    maxWindowHeightRef.current = window.innerHeight;

    const handleResize = () => {
      if (!keyboardVisibleRef.current) {
        maxWindowHeightRef.current = Math.max(maxWindowHeightRef.current, window.innerHeight);
      }
    };
    window.addEventListener('resize', handleResize);

    let keyboardShowListener: any = null;
    let keyboardHideListener: any = null;
    let insetsListener: any = null;

    const doc = document.documentElement;

    const updateCSSVariables = () => {
      const isKeyboardOpen = keyboardVisibleRef.current;
      
      // Determine if layout viewport has shrunk natively due to keyboard
      const isLayoutResized = isKeyboardOpen && 
        maxWindowHeightRef.current > 0 && 
        (window.innerHeight < maxWindowHeightRef.current - 80);
      
      // Detect Android SDK version from user agent
      let isAndroid = false;
      let androidVersion = 0;
      if (typeof navigator !== 'undefined') {
        isAndroid = navigator.userAgent.toLowerCase().includes('android');
        const match = navigator.userAgent.match(/Android\s+([0-9]+)/);
        if (match) {
          androidVersion = parseInt(match[1], 10);
        }
      }

      // Legacy Android mode (Android 14 or older, API <= 34) does not draw edge-to-edge
      const isLegacyAndroid = isAndroid && androidVersion > 0 && androidVersion <= 14;
      const edgeMode = isLegacyAndroid ? 0 : 1;

      // Measure native env() safe areas dynamically with CSS feature detection fallback
      let hasSafeTopSupport = false;
      let hasSafeBottomSupport = false;
      let nativeSafeTop = 0;
      let nativeSafeBottom = 0;

      if (typeof window !== 'undefined' && document.body) {
        const testDiv = document.createElement('div');
        testDiv.style.paddingTop = 'env(safe-area-inset-top, 999px)';
        testDiv.style.paddingBottom = 'env(safe-area-inset-bottom, 999px)';
        testDiv.style.position = 'fixed';
        testDiv.style.visibility = 'hidden';
        document.body.appendChild(testDiv);
        
        const computed = window.getComputedStyle(testDiv);
        const pt = computed.paddingTop;
        const pb = computed.paddingBottom;
        
        hasSafeTopSupport = pt !== '999px' && pt !== '999.00px' && pt !== '999.0px';
        hasSafeBottomSupport = pb !== '999px' && pb !== '999.00px' && pb !== '999.0px';
        
        nativeSafeTop = hasSafeTopSupport ? (parseFloat(pt) || 0) : 0;
        nativeSafeBottom = hasSafeBottomSupport ? (parseFloat(pb) || 0) : 0;
        
        document.body.removeChild(testDiv);
      }

      // If natively resized, the layout viewport already excludes keyboard, so CSS keyboard height is 0
      const keyboardHeight = (isKeyboardOpen && !isLayoutResized) ? keyboardHeightRef.current : 0;
      
      // If natively padded, safe area insets are already applied outside the WebView container, so CSS safe areas are 0
      // We prioritize the browser's native env() values if they are supported, falling back to plugin metrics otherwise.
      // In legacy Android mode (Android <= 14), fitsSystemWindows bounds the WebView, so safe area padding is 0.
      const safeTop = isLegacyAndroid ? 0 : (hasSafeTopSupport ? nativeSafeTop : statusBarHeightRef.current);
      const safeBottom = isKeyboardOpen ? 0 : (isLegacyAndroid ? 0 : (hasSafeBottomSupport ? nativeSafeBottom : navBarHeightRef.current));
      const safeLeft = (isKeyboardOpen || isLegacyAndroid) ? 0 : navBarLeftRef.current;
      const safeRight = (isKeyboardOpen || isLegacyAndroid) ? 0 : navBarRightRef.current;

      // Usable bottom is keyboard height if open, else safe bottom (navigation bar)
      const usableBottom = isKeyboardOpen ? keyboardHeight : safeBottom;

      doc.style.setProperty('--flow-safe-top', `${safeTop}px`);
      doc.style.setProperty('--flow-safe-bottom', `${safeBottom}px`);
      doc.style.setProperty('--flow-safe-left', `${safeLeft}px`);
      doc.style.setProperty('--flow-safe-right', `${safeRight}px`);
      doc.style.setProperty('--flow-keyboard-height', `${keyboardHeight}px`);
      doc.style.setProperty('--flow-android-edge-mode', `${edgeMode}`);

      doc.style.setProperty('--safe-top', `${safeTop}px`);
      doc.style.setProperty('--safe-bottom', `${safeBottom}px`);
      doc.style.setProperty('--safe-left', `${safeLeft}px`);
      doc.style.setProperty('--safe-right', `${safeRight}px`);
      doc.style.setProperty('--keyboard-height', `${keyboardHeight}px`);
      doc.style.setProperty('--keyboard-open', isKeyboardOpen ? '1' : '0');
      doc.style.setProperty('--visual-viewport-height', `${window.visualViewport?.height ?? window.innerHeight}px`);
      doc.style.setProperty('--usable-bottom', `${usableBottom}px`);
      
      // Backward compatibility variables
      doc.style.setProperty('--safe-area-top', `${safeTop}px`);
      doc.style.setProperty('--safe-area-bottom', `${safeBottom}px`);
      doc.style.setProperty('--safe-area-left', `${safeLeft}px`);
      doc.style.setProperty('--safe-area-right', `${safeRight}px`);
    };

    const setupListeners = async () => {
      // 1. Initial visual viewport dimensions
      if (window.visualViewport) {
        doc.style.setProperty('--visual-viewport-height', `${window.visualViewport.height}px`);
      }

      // 2. Query initial insets from native plugin
      if (Capacitor.isNativePlatform() && Capacitor.getPlatform() === 'android') {
        try {
          const initialInsets = await SystemBarScrim.getInsets();
          statusBarHeightRef.current = initialInsets.statusBarHeight;
          navBarHeightRef.current = initialInsets.navigationBarInsetBottom ?? initialInsets.navigationBarHeight;
          navBarLeftRef.current = initialInsets.navigationBarInsetLeft ?? 0;
          navBarRightRef.current = initialInsets.navigationBarInsetRight ?? 0;
          keyboardHeightRef.current = initialInsets.keyboardHeight;
          keyboardVisibleRef.current = initialInsets.keyboardVisible;
          updateCSSVariables();
        } catch (e) {
          console.warn('Failed to get initial native insets:', e);
        }

        // 3. Native Keyboard Event Listeners
        try {
          const { Keyboard } = await import('@capacitor/keyboard');
          
          keyboardShowListener = await Keyboard.addListener('keyboardWillShow', (info) => {
            keyboardHeightRef.current = info.keyboardHeight;
            keyboardVisibleRef.current = true;
            updateCSSVariables();

            // Scroll the focused input into view after keyboard opens
            setTimeout(() => {
              const activeEl = document.activeElement;
              if (activeEl && (activeEl.tagName === 'INPUT' || activeEl.tagName === 'TEXTAREA' || activeEl.hasAttribute('contenteditable'))) {
                activeEl.scrollIntoView({ block: 'nearest', behavior: 'smooth' });
              }
            }, 180);
          });

          keyboardHideListener = await Keyboard.addListener('keyboardWillHide', () => {
            keyboardVisibleRef.current = false;
            updateCSSVariables();
          });
        } catch (e) {
          console.warn('Capacitor Keyboard listener configuration failed:', e);
        }

        // 4. Native Insets Listener
        try {
          insetsListener = await SystemBarScrim.addListener('insetsChanged', (insets: any) => {
            statusBarHeightRef.current = insets.statusBarHeight;
            navBarHeightRef.current = insets.navigationBarInsetBottom ?? insets.navigationBarHeight;
            navBarLeftRef.current = insets.navigationBarInsetLeft ?? 0;
            navBarRightRef.current = insets.navigationBarInsetRight ?? 0;
            // Only update keyboard variables from insets if the keyboard is active
            if (insets.keyboardVisible) {
              keyboardHeightRef.current = insets.keyboardHeight;
              keyboardVisibleRef.current = true;
            } else {
              keyboardVisibleRef.current = false;
            }
            updateCSSVariables();
          });
        } catch (e) {
          console.warn('SystemBarScrim insets listener failed:', e);
        }
      }

      // 5. Visual Viewport listeners as fallback / cross-check
      if (window.visualViewport) {
        const handleViewportChange = () => {
          const vvh = window.visualViewport?.height ?? window.innerHeight;
          doc.style.setProperty('--visual-viewport-height', `${vvh}px`);

          // Fallback keyboard height calculation for web/mobile browsers
          if (!Capacitor.isNativePlatform()) {
            const currentKeyboardHeight = Math.max(0, window.innerHeight - vvh);
            const isKeyboardOpen = currentKeyboardHeight > 60; // keyboard threshold
            
            keyboardHeightRef.current = currentKeyboardHeight;
            keyboardVisibleRef.current = isKeyboardOpen;
            updateCSSVariables();
          }
        };

        window.visualViewport.addEventListener('resize', handleViewportChange);
        window.visualViewport.addEventListener('scroll', handleViewportChange);
        
        return () => {
          window.visualViewport?.removeEventListener('resize', handleViewportChange);
          window.visualViewport?.removeEventListener('scroll', handleViewportChange);
        };
      }
      return undefined;
    };

    const cleanupPromise = setupListeners();

    // Initial run
    updateCSSVariables();

    return () => {
      window.removeEventListener('resize', handleResize);
      cleanupPromise.then((cleanupFn) => {
        cleanupFn?.();
      });
      if (keyboardShowListener) keyboardShowListener.remove();
      if (keyboardHideListener) keyboardHideListener.remove();
      if (insetsListener) insetsListener.remove();
    };
  }, []);

  return null;
}
