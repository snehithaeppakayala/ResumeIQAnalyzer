import API from "./api";

export const registerUser = async (data: {
    username: string;
    email: string;
    password: string;
}) => {
    const response = await API.post("/users/register", data);
    return response.data;
};

export const loginUser = async (data: {
    email: string;
    password: string;
}) => {
    const response = await API.post("/users/login", data);
    return response.data;
};