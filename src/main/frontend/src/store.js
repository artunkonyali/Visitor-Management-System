import { writable } from 'svelte/store';

export const authStore = writable({
    isAuthenticated: false,
    user: null
});

// --- CUSTOM NATIVE ROUTER ---
export const currentPath = writable(window.location.pathname);

export function navigate(path) {
    window.history.pushState(null, '', path);
    currentPath.set(path);
}

// Listen for browser back/forward buttons
window.addEventListener('popstate', () => {
    currentPath.set(window.location.pathname);
});