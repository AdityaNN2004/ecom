export const getUserRole = () => {
  const token = localStorage.getItem("token");
  if (!token) return null;

  try {
    // A JWT has 3 parts separated by dots. The middle part is the payload.
    const payload = JSON.parse(atob(token.split(".")[1]));
    return payload.role; // This will be "ADMIN" or "CUSTOMER"
  } catch (error) {
    console.error("Failed to decode token", error);
    return null;
  }
};