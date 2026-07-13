// Product Filter Functionality
document.addEventListener('DOMContentLoaded', function() {

    // Category Filter
    const categoryFilters = document.querySelectorAll('.category-filter');
    const priceFilters = document.querySelectorAll('.price-filter');
    const productItems = document.querySelectorAll('.product-item');
    const sortSelect = document.getElementById('sortBy');
    const clearFiltersBtn = document.getElementById('clearFilters');
    const noResults = document.getElementById('noResults');
    const productCount = document.getElementById('productCount');

    if (categoryFilters.length > 0) {
        // Filter products
        function filterProducts() {
            const selectedCategories = Array.from(categoryFilters)
                .filter(cb => cb.checked)
                .map(cb => cb.value);

            const selectedPrices = Array.from(priceFilters)
                .filter(cb => cb.checked)
                .map(cb => cb.value);

            let visibleCount = 0;

            productItems.forEach(item => {
                const category = item.getAttribute('data-category');
                const price = parseFloat(item.getAttribute('data-price'));

                let categoryMatch = selectedCategories.length === 0 ||
                                   selectedCategories.includes(category);

                let priceMatch = selectedPrices.length === 0 ||
                                selectedPrices.some(range => {
                                    if (range === '0-100') return price < 100;
                                    if (range === '100-300') return price >= 100 && price < 300;
                                    if (range === '300-500') return price >= 300 && price < 500;
                                    if (range === '500-1000') return price >= 500 && price < 1000;
                                    if (range === '1000+') return price >= 1000;
                                    return false;
                                });

                if (categoryMatch && priceMatch) {
                    item.style.display = 'block';
                    visibleCount++;
                } else {
                    item.style.display = 'none';
                }
            });

            // Update count and show no results message
            if (productCount) {
                productCount.textContent = visibleCount;
            }

            if (noResults) {
                noResults.style.display = visibleCount === 0 ? 'block' : 'none';
            }
        }

        // Sort products
        function sortProducts() {
            if (!sortSelect) return;

            const sortValue = sortSelect.value;
            const productsGrid = document.getElementById('productsGrid');
            const items = Array.from(productItems);

            items.sort((a, b) => {
                const priceA = parseFloat(a.getAttribute('data-price'));
                const priceB = parseFloat(b.getAttribute('data-price'));
                const nameA = a.querySelector('h5').textContent;
                const nameB = b.querySelector('h5').textContent;

                switch(sortValue) {
                    case 'price-low':
                        return priceA - priceB;
                    case 'price-high':
                        return priceB - priceA;
                    case 'name':
                        return nameA.localeCompare(nameB);
                    default:
                        return 0;
                }
            });

            items.forEach(item => productsGrid.appendChild(item));
        }

        // Clear all filters
        if (clearFiltersBtn) {
            clearFiltersBtn.addEventListener('click', function() {
                categoryFilters.forEach(cb => cb.checked = false);
                priceFilters.forEach(cb => cb.checked = false);
                filterProducts();
            });
        }

        // Event listeners
        categoryFilters.forEach(filter => {
            filter.addEventListener('change', filterProducts);
        });

        priceFilters.forEach(filter => {
            filter.addEventListener('change', filterProducts);
        });

        if (sortSelect) {
            sortSelect.addEventListener('change', sortProducts);
        }
    }

    // Contact Form Validation
    const contactForm = document.getElementById('contactForm');
    if (contactForm) {
        contactForm.addEventListener('submit', function(event) {
            if (!contactForm.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            contactForm.classList.add('was-validated');
        });
    }

    // Product Detail Image Gallery
    const thumbnails = document.querySelectorAll('.thumbnail-img');
    const mainImage = document.querySelector('.product-detail-image img');

    thumbnails.forEach(thumbnail => {
        thumbnail.addEventListener('click', function() {
            thumbnails.forEach(t => t.classList.remove('active'));
            this.classList.add('active');
            if (mainImage) {
                mainImage.src = this.src;
            }
        });
    });

    // Smooth scroll for anchor links
    document.querySelectorAll('a[href^="#"]').forEach(anchor => {
        anchor.addEventListener('click', function (e) {
            e.preventDefault();
            const target = document.querySelector(this.getAttribute('href'));
            if (target) {
                target.scrollIntoView({
                    behavior: 'smooth',
                    block: 'start'
                });
            }
        });
    });

    // Add to cart animation (placeholder)
    const addToCartButtons = document.querySelectorAll('.product-card button');
    addToCartButtons.forEach(button => {
        button.addEventListener('click', function(e) {
            e.preventDefault();
            const originalText = this.innerHTML;
            this.innerHTML = '<i class="fas fa-check"></i> Added';
            this.disabled = true;

            setTimeout(() => {
                this.innerHTML = originalText;
                this.disabled = false;
            }, 2000);
        });
    });
});