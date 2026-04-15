// Toggle password visibility
function togglePassword() {
    const input = document.getElementById('password');
    const icon = document.getElementById('eye-icon');
    const isHidden = input.type === 'password';

    // Switch between password and text
    input.type = isHidden ? 'text' : 'password';

    // Change eye icon based on state
    icon.innerHTML = isHidden
        ? `<path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8
           a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4
           c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0
           1 1-4.24-4.24"/>
           <line x1="1" y1="1" x2="23" y2="23"/>`
        : `<path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
           <circle cx="12" cy="12" r="3"/>`;
}

// Add loading state when form is submitted
document.querySelector('form').addEventListener('submit', function() {
    const btn = document.querySelector('.btn-signin');

    // Show loading spinner on button
    btn.innerHTML = `
        <svg xmlns="http://www.w3.org/2000/svg"
             viewBox="0 0 24 24" fill="none"
             stroke="currentColor" stroke-width="2"
             style="animation: spin 0.8s linear infinite;
                    width: 20px; height: 20px;">
            <path d="M21 12a9 9 0 1 1-6.22-8.56"/>
        </svg>
        Signing in...
    `;
    btn.disabled = true;

    // Add spin animation
    const style = document.createElement('style');
    style.textContent =
        '@keyframes spin { to { transform: rotate(360deg); } }';
    document.head.appendChild(style);
});