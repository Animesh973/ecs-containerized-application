/**
 * smoothScroll.js — RAF-powered smooth scroll utility
 * Uses ease-out-quart easing: 1 - (1-t)^4
 * Cancellable if user scrolls manually during animation.
 */

let activeAnimation = null;

/**
 * Smoothly scroll to a target element or Y position.
 * @param {HTMLElement|number} target — DOM element or absolute Y pixel position
 * @param {Object} [options]
 * @param {number} [options.duration=800] — animation duration in ms
 * @param {number} [options.offset=0] — extra offset (e.g. for fixed headers)
 * @param {Function} [options.onComplete] — callback after scroll finishes
 */
export function smoothScrollTo(target, options = {}) {
  const { duration = 800, offset = 0, onComplete } = options;

  // Cancel any in-flight animation
  if (activeAnimation) {
    cancelAnimationFrame(activeAnimation.rafId);
    window.removeEventListener('wheel', activeAnimation.cancel);
    window.removeEventListener('touchmove', activeAnimation.cancel);
    activeAnimation = null;
  }

  const startY = window.scrollY;
  const targetY =
    typeof target === 'number'
      ? target
      : target.getBoundingClientRect().top + startY - offset;
  const distance = targetY - startY;

  if (Math.abs(distance) < 1) {
    onComplete?.();
    return;
  }

  const startTime = performance.now();
  let cancelled = false;

  const cancel = () => {
    cancelled = true;
    if (activeAnimation?.rafId) {
      cancelAnimationFrame(activeAnimation.rafId);
    }
    window.removeEventListener('wheel', cancel);
    window.removeEventListener('touchmove', cancel);
    activeAnimation = null;
  };

  // Cancel on user-initiated scroll
  window.addEventListener('wheel', cancel, { passive: true, once: true });
  window.addEventListener('touchmove', cancel, { passive: true, once: true });

  function easeOutQuart(t) {
    return 1 - Math.pow(1 - t, 4);
  }

  function step(currentTime) {
    if (cancelled) return;

    const elapsed = currentTime - startTime;
    const progress = Math.min(elapsed / duration, 1);
    const easedProgress = easeOutQuart(progress);

    window.scrollTo(0, startY + distance * easedProgress);

    if (progress < 1) {
      activeAnimation.rafId = requestAnimationFrame(step);
    } else {
      window.removeEventListener('wheel', cancel);
      window.removeEventListener('touchmove', cancel);
      activeAnimation = null;
      onComplete?.();
    }
  }

  activeAnimation = { rafId: requestAnimationFrame(step), cancel };
}

export default smoothScrollTo;
