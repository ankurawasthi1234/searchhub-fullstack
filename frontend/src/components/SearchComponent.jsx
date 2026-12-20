
import { useEffect, useState } from 'react';
import { searchProducts } from '../services/ProductService';

const SearchComponent = () => {
    const [query, setQuery] = useState('');
    const [category, setCategory] = useState('');
    const [page, setPage] = useState(0);
    const [size] = useState(10);

    const [products, setProducts] = useState([]);
    const [total, setTotal] = useState(0);
    const [totalPages, setTotalPages] = useState(0);

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');

    useEffect(() => {
        const controller = new AbortController();

        const timer = setTimeout(async () => {
            try {
                setLoading(true);
                setError('');

                const data = await searchProducts(
                    { q: query, category, page, size },
                    controller.signal
                );

                setProducts(data.items);
                setTotal(data.total);
                setTotalPages(data.totalPages);
            } catch (err) {
                if (!controller.signal.aborted) {
                    console.error('API Error:', err);

                    if (err.response) {
                        setError(
                            `Server Error: ${err.response.status} - ${err.response.data?.message || err.message
                            }`
                        );
                    } else if (err.request) {
                        setError('Backend is not reachable. Check Spring Boot.');
                    } else {
                        setError(err.message);
                    }
                }
            } finally {
                if (!controller.signal.aborted) {
                    setLoading(false);
                }
            }
        }, 300);

        return () => {
            clearTimeout(timer);
            controller.abort();
        };
    }, [query, category, page, size]);

    const handleSearch = (value) => {
        setQuery(value);
        setPage(0);
    };

    const handleCategoryChange = (value) => {
        setCategory(value);
        setPage(0);
    };

    return (
        <div className="container mt-5">
            <h2 className="mb-4">SearchHub - Product Catalog</h2>

            <div className="row mb-4">
                <div className="col-md-8">
                    <label htmlFor="productSearch" className="form-label">
                        Search products
                    </label>
                    <input
                        id="productSearch"
                        type="text"
                        className="form-control"
                        placeholder="Search products..."
                        value={query}
                        onChange={(e) => handleSearch(e.target.value)}
                    />
                </div>

                <div className="col-md-4">
                    <label htmlFor="category" className="form-label">
                        Category
                    </label>
                    <select
                        id="category"
                        className="form-select"
                        value={category}
                        onChange={(e) => handleCategoryChange(e.target.value)}
                    >
                        <option value="">All Categories</option>
                        <option value="TOOLS">Tools</option>
                        <option value="OFFICE">Office</option>
                        <option value="ELECTRONICS">Electronics</option>
                    </select>
                </div>
            </div>

            {loading && <p role="status">Loading products...</p>}

            {error && (
                <div className="alert alert-danger" role="alert">
                    {error}
                </div>
            )}

            {!loading && !error && products.length === 0 && (
                <p>No products found.</p>
            )}

            {!loading && !error && products.length > 0 && (
                <>
                    <p>Showing {products.length} of {total} products</p>

                    <div className="table-responsive">
                        <table className="table table-bordered table-striped">
                            <thead className="table-dark">
                                <tr>
                                    <th scope="col">Product ID</th>
                                    <th scope="col">Name</th>
                                    <th scope="col">Category</th>
                                    <th scope="col">Price</th>
                                </tr>
                            </thead>

                            <tbody>
                                {products.map((product) => (
                                    <tr key={product.id}>
                                        <td>{product.id}</td>
                                        <td>{product.name}</td>
                                        <td>{product.category}</td>
                                        <td>
                                            {(product.priceCents / 100).toLocaleString(
                                                'en-US',
                                                {
                                                    style: 'currency',
                                                    currency: 'USD'
                                                }
                                            )}
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>

                    <div className="d-flex align-items-center gap-3">
                        <button
                            className="btn btn-outline-primary"
                            disabled={page === 0 || loading}
                            onClick={() => setPage((prev) => prev - 1)}
                        >
                            Previous
                        </button>

                        <span>
                            Page {page + 1} of {totalPages}
                        </span>

                        <button
                            className="btn btn-outline-primary"
                            disabled={page + 1 >= totalPages || loading}
                            onClick={() => setPage((prev) => prev + 1)}
                        >
                            Next
                        </button>
                    </div>
                </>
            )}
        </div>
    );
};

export default SearchComponent;
