
import axios from 'axios';

const API_URL = 'http://localhost:8080/api/products/search';

export const searchProducts = async (
  { q = '', category = '', page = 0, size = 10 },
  signal
) => {
  const response = await axios.get(API_URL, {
    params: { q, category, page, size },
    signal
  });

  return response.data;
};
