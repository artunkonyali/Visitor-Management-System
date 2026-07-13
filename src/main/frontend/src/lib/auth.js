import { writable } from 'svelte/store';


const storedToken = localStorage.getItem('token');
const storedRole = localStorage.getItem('role');
const storedUsername = localStorage.getItem('username');


export const auth = writable({
    token: storedToken || null,
    role: storedRole || null,
    username: storedUsername || null,
    isAuthenticated: !!storedToken
});


export function loginUser(token, role, username) {

    localStorage.setItem('token', token);
    localStorage.setItem('role', role);
    localStorage.setItem('username', username);


    auth.set({
        token,
        role,
        username,
        isAuthenticated: true
    });
}


export function logoutUser() {
    localStorage.removeItem('token');
    localStorage.removeItem('role');
    localStorage.removeItem('username');

    auth.set({
        token: null,
        role: null,
        username: null,
        isAuthenticated: false
    });
}