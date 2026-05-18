const DEFAULT_API_BASE_URL = "http://localhost:8081";

export const getApiBaseUrl = () => {
  const rawValue = import.meta.env.VITE_API_URL || DEFAULT_API_BASE_URL;
  const cleanedValue = String(rawValue).trim().replace(/^['"]|['"]$/g, "").replace(/\/+$/, "");

  try {
    const url = new URL(cleanedValue);
    if (url.protocol === "http:" || url.protocol === "https:") {
      return url.toString().replace(/\/+$/, "");
    }
  } catch {}

  return DEFAULT_API_BASE_URL;
};

export const apiUrl = (path) => `${getApiBaseUrl()}${path.startsWith("/") ? path : `/${path}`}`;
