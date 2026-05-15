import { useRef, useCallback } from 'react';

export function useInfiniteScroll(callback: () => void, hasMore: boolean) {
  const observerRef = useRef<IntersectionObserver | null>(null);
  const sentinelRef = useCallback(
    (node: HTMLElement | null) => {
      if (observerRef.current) observerRef.current.disconnect();
      if (!node || !hasMore) return;
      observerRef.current = new IntersectionObserver(
        (entries) => {
          if (entries[0].isIntersecting) callback();
        },
        { rootMargin: '200px' }
      );
      observerRef.current.observe(node);
    },
    [callback, hasMore]
  );
  return sentinelRef;
}
