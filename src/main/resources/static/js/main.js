(() => {
  const carousel = document.querySelector('[data-carousel]');
  if (carousel) {
    const slides = [...carousel.querySelectorAll('[data-slide]')];
    const dots = [...carousel.querySelectorAll('[data-dot]')];
    let current = 0;
    let timer = null;

    const show = (index) => {
      current = (index + slides.length) % slides.length;
      slides.forEach((slide, slideIndex) => slide.classList.toggle('is-active', slideIndex === current));
      dots.forEach((dot, dotIndex) => {
        dot.classList.toggle('active', dotIndex === current);
        dot.setAttribute('aria-current', dotIndex === current ? 'true' : 'false');
      });
    };
    const stop = () => {
      if (timer) window.clearInterval(timer);
      timer = null;
    };
    const start = () => {
      stop();
      timer = window.setInterval(() => show(current + 1), 6000);
    };

    carousel.querySelector('[data-prev]')?.addEventListener('click', () => { show(current - 1); start(); });
    carousel.querySelector('[data-next]')?.addEventListener('click', () => { show(current + 1); start(); });
    dots.forEach((dot, index) => dot.addEventListener('click', () => { show(index); start(); }));
    carousel.addEventListener('mouseenter', stop);
    carousel.addEventListener('mouseleave', start);
    carousel.addEventListener('focusin', stop);
    carousel.addEventListener('focusout', start);
    start();
  }

  document.querySelectorAll('input[type="tel"][pattern]').forEach((input) => {
    input.addEventListener('input', () => {
      input.value = input.value.replace(/\D/g, '').slice(0, 10);
      input.setCustomValidity(input.validity.patternMismatch
        ? 'Enter a valid 10-digit Indian mobile number.'
        : '');
    });
  });

  const trackingCode = document.querySelector('[data-tracking-code]');
  const copyTrackingButton = document.querySelector('[data-copy-tracking-code]');
  copyTrackingButton?.addEventListener('click', async () => {
    if (!trackingCode) return;
    const code = trackingCode.textContent.trim();
    try {
      if (navigator.clipboard && window.isSecureContext) {
        await navigator.clipboard.writeText(code);
      } else {
        const temporaryInput = document.createElement('textarea');
        temporaryInput.value = code;
        temporaryInput.setAttribute('readonly', '');
        temporaryInput.style.position = 'fixed';
        temporaryInput.style.opacity = '0';
        document.body.appendChild(temporaryInput);
        temporaryInput.select();
        document.execCommand('copy');
        temporaryInput.remove();
      }
      copyTrackingButton.textContent = 'Copied';
    } catch (_error) {
      copyTrackingButton.textContent = 'Copy unavailable';
    }
  });

  document.querySelectorAll('[data-notice-search]').forEach((search) => {
    const cards = [...document.querySelectorAll('[data-notice-card]')];
    search.addEventListener('input', () => {
      const query = search.value.trim().toLowerCase();
      cards.forEach((card) => {
        card.hidden = query !== '' && !card.textContent.toLowerCase().includes(query);
      });
    });
  });

  document.addEventListener('click', (event) => {
    document.querySelectorAll('.portal-dropdown[open]').forEach((dropdown) => {
      if (!dropdown.contains(event.target)) dropdown.removeAttribute('open');
    });
  });
})();
