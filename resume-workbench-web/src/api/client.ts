const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080").replace(/\/$/, "");

function buildUrl(path: string) {
  return `${API_BASE_URL}${path}`;
}

async function parseError(response: Response) {
  try {
    const data = await response.json();
    if (data && typeof data === "object" && "error" in data) {
      return String(data.error);
    }
  } catch {
    // ignore parse failure and fall back to status text
  }

  return response.statusText || "请求失败";
}

export async function postJson<TResponse>(path: string, payload: unknown): Promise<TResponse> {
  const response = await fetch(buildUrl(path), {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify(payload)
  });

  if (!response.ok) {
    throw new Error(await parseError(response));
  }

  return response.json() as Promise<TResponse>;
}

export async function postFormData<TResponse>(path: string, formData: FormData): Promise<TResponse> {
  const response = await fetch(buildUrl(path), {
    method: "POST",
    body: formData
  });

  if (!response.ok) {
    throw new Error(await parseError(response));
  }

  return response.json() as Promise<TResponse>;
}
