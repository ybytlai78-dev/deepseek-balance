import { useEffect, useRef, useState } from 'react';

/**
 * Animates a number from 0 to the target value using easeOutCubic easing.
 * Respects prefers-reduced-motion — jumps to final value instantly.
 * Resets and re-animates when target changes by more than 1%.
 */
export function useCountUp(target: number, duration = 600): number {
  const [value, setValue] = useState(0);
  const frameRef = useRef<number>(0);
  const startRef = useRef<number>(0);
  const prevTargetRef = useRef<number>(target);

  useEffect(() => {
    const mq = window.matchMedia('(prefers-reduced-motion: reduce)');
    if (mq.matches) {
      setValue(target);
      prevTargetRef.current = target;
      return;
    }

    // Skip re-animation if target changed by less than 1%
    const change = Math.abs(target - prevTargetRef.current);
    const max = Math.max(Math.abs(target), Math.abs(prevTargetRef.current));
    if (prevTargetRef.current !== 0 && change / max < 0.01) {
      prevTargetRef.current = target;
      return;
    }
    prevTargetRef.current = target;

    startRef.current = performance.now();
    let mounted = true;

    const animate = (now: number) => {
      if (!mounted) return;
      const elapsed = now - startRef.current;
      const progress = Math.min(elapsed / duration, 1);
      // easeOutCubic
      const eased = 1 - Math.pow(1 - progress, 3);
      setValue(target * eased);
      if (progress < 1) {
        frameRef.current = requestAnimationFrame(animate);
      }
    };

    frameRef.current = requestAnimationFrame(animate);

    return () => {
      mounted = false;
      if (frameRef.current) cancelAnimationFrame(frameRef.current);
    };
  }, [target, duration]);

  return value;
}
