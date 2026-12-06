// Rotate one small, composited image; pause it when the home page is hidden.
(function () {
  function syncVisibility() {
    document.documentElement.className = document.hidden ? 'page-hidden' : '';
  }
  document.addEventListener('visibilitychange', syncVisibility);
  syncVisibility();
}());
