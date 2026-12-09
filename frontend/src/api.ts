import axios from "axios";

const API_URL = "https://contactapp-springboot.onrender.com/contacts";

export interface Contact {
  id?: number;
  name: string;
  email: string;
  phone: string;
}

export type ContactRequest = Pick<Contact, "name" | "email" | "phone">;

const toContactRequest = ({ name, email, phone }: ContactRequest) => ({ name, email, phone });

export const getContacts = () => axios.get<Contact[]>(API_URL);
export const addContact = (contact: ContactRequest) => axios.post<Contact>(API_URL, toContactRequest(contact));
export const updateContact = (id: number, contact: ContactRequest) =>
  axios.put<Contact>(`${API_URL}/${id}`, toContactRequest(contact));
export const deleteContact = (id: number) => axios.delete(`${API_URL}/${id}`);
