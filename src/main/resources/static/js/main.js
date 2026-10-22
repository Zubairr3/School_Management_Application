(() => {
  const carousel = document.querySelector('[data-carousel]');
  if (carousel) {
    const slides = [...carousel.querySelectorAll('[data-slide]')];
    const dots = [...carousel.querySelectorAll('[data-dot]')];
    let current = 0;
    let timer = null;
    const show = (index) => {
      current = (index + slides.length) % slides.length;
      slides.forEach((slide, i) => slide.classList.toggle('is-active', i === current));
      dots.forEach((dot, i) => {
        dot.classList.toggle('active', i === current);
        dot.setAttribute('aria-current', i === current ? 'true' : 'false');
      });
    };
    const stop = () => { if (timer) window.clearInterval(timer); timer = null; };
    const start = () => { stop(); timer = window.setInterval(() => show(current + 1), 6000); };
    carousel.querySelector('[data-prev]')?.addEventListener('click', () => { show(current - 1); start(); });
    carousel.querySelector('[data-next]')?.addEventListener('click', () => { show(current + 1); start(); });
    dots.forEach((dot, index) => dot.addEventListener('click', () => { show(index); start(); }));
    carousel.addEventListener('mouseenter', stop);
    carousel.addEventListener('mouseleave', start);
    carousel.addEventListener('focusin', stop);
    carousel.addEventListener('focusout', start);
    start();
  }

  const menuButton = document.querySelector('.mobile-nav-toggle');
  const navigation = document.querySelector('#primary-navigation');
  menuButton?.addEventListener('click', () => {
    const open = menuButton.getAttribute('aria-expanded') !== 'true';
    menuButton.setAttribute('aria-expanded', String(open));
    navigation?.classList.toggle('is-open', open);
  });

  document.querySelectorAll('form').forEach((form) => {
    form.querySelectorAll('input[pattern], input[type="tel"]').forEach((input) => {
      input.addEventListener('input', () => {
        input.setCustomValidity(input.validity.patternMismatch ? 'Enter a valid 10-digit Indian mobile number.' : '');
      });
    });
  });

  document.addEventListener('click', (event) => {
    document.querySelectorAll('.portal-dropdown[open]').forEach((dropdown) => {
      if (!dropdown.contains(event.target)) dropdown.removeAttribute('open');
    });
  });
})();
