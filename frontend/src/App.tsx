import React, { useEffect, useState, useRef } from "react";
import { getContacts, addContact, updateContact, deleteContact, Contact } from "./api";
import {
  Container, TextField, Button, Table, TableBody, TableCell, TableContainer, TableHead, TableRow,
  Paper, IconButton, Dialog, DialogActions, DialogContent, DialogTitle, Tooltip
} from "@mui/material";
import { Edit, Delete } from "@mui/icons-material";

const App: React.FC = () => {
  const [contacts, setContacts] = useState<Contact[]>([]);
  const [newContact, setNewContact] = useState<Contact>({ name: "", email: "", phone: "" });
  const [open, setOpen] = useState(false);
  const [editContact, setEditContact] = useState<Contact | null>(null);

  const [errors, setErrors] = useState<Partial<Record<"name" | "email" | "phone", string>>>({});
  const [tooltipOpen, setTooltipOpen] = useState<Partial<Record<"name" | "email" | "phone", boolean>>>({});
  const tooltipTimers = useRef<Record<string, number>>({});

  const [editErrors, setEditErrors] = useState<Partial<Record<"name" | "email" | "phone", string>>>({});
  const [editTooltipOpen, setEditTooltipOpen] = useState<Partial<Record<"name" | "email" | "phone", boolean>>>({});
  const editTooltipTimers = useRef<Record<string, number>>({});

  useEffect(() => {
    loadContacts();
  }, []);

  // Keepalive ping: wake backend every 10 minutes so free services don't sleep
  useEffect(() => {
    const KEEPALIVE_MS = 10 * 60 * 1000; // 10 minutes
    const id = setInterval(async () => {
      try {
        await getContacts();
        // Successful ping warms the backend; no UI change needed
        console.debug("Keepalive: pinged backend to keep awake");
      } catch (err) {
        console.warn("Keepalive ping failed", err);
      }
    }, KEEPALIVE_MS);
    return () => clearInterval(id);
  }, []);

  const loadContacts = async () => {
    const response = await getContacts();
    setContacts(response.data);
  };

  const validateContact = (contact: Contact) => {
    const errs: Partial<Record<"name" | "email" | "phone", string>> = {};
    if (!contact.name || !contact.name.trim()) errs.name = "Name is required";
    else if (contact.name.length > 255) errs.name = "Name must be 255 characters or fewer";

    if (!contact.email || !contact.email.trim()) errs.email = "Email is required";
    else if (contact.email.length > 255) errs.email = "Email must be 255 characters or fewer";
    else {
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
      if (!emailRegex.test(contact.email)) errs.email = "Email is invalid";
    }

    if (contact.phone && contact.phone.length > 255) errs.phone = "Phone must be 255 characters or fewer";
    return errs;
  };

  const showTooltip = (field: "name" | "email" | "phone", isEdit = false) => {
    if (isEdit) {
      setEditTooltipOpen(prev => ({ ...prev, [field]: true }));
      if (editTooltipTimers.current[field]) window.clearTimeout(editTooltipTimers.current[field]);
      editTooltipTimers.current[field] = window.setTimeout(() => {
        setEditTooltipOpen(prev => ({ ...prev, [field]: false }));
      }, 5000) as unknown as number;
    } else {
      setTooltipOpen(prev => ({ ...prev, [field]: true }));
      if (tooltipTimers.current[field]) window.clearTimeout(tooltipTimers.current[field]);
      tooltipTimers.current[field] = window.setTimeout(() => {
        setTooltipOpen(prev => ({ ...prev, [field]: false }));
      }, 5000) as unknown as number;
    }
  };

  useEffect(() => {
    return () => {
      Object.values(tooltipTimers.current).forEach(t => window.clearTimeout(t));
      Object.values(editTooltipTimers.current).forEach(t => window.clearTimeout(t));
    };
  }, []);

  const handleAdd = async () => {
    const validation = validateContact(newContact);
    setErrors(validation);
    if (Object.keys(validation).length > 0) {
      Object.keys(validation).forEach(k => showTooltip(k as "name" | "email" | "phone"));
      return;
    }
    try {
      await addContact(newContact);
      setNewContact({ name: "", email: "", phone: "" });
      setErrors({});
      loadContacts();
    } catch (err) {
      console.error("Failed to add contact:", err);
    }
  };

  const handleEditClick = (contact: Contact) => {
    setEditContact(contact);
    setOpen(true);
  };

  const handleEditSave = async () => {
    if (!editContact) return;
    const validation = validateContact(editContact);
    setEditErrors(validation);
    if (Object.keys(validation).length > 0) {
      Object.keys(validation).forEach(k => showTooltip(k as "name" | "email" | "phone", true));
      return;
    }
    try {
      await updateContact(editContact.id!, editContact);
      setOpen(false);
      setEditErrors({});
      loadContacts();
    } catch (err) {
      console.error("Failed to save edit:", err);
    }
  };

  const handleDelete = async (id: number) => {
    await deleteContact(id);
    loadContacts();
  };

  const addHasErrors = Object.values(errors).some(Boolean);
  const addDisabled = !newContact.name.trim() || !newContact.email.trim() || addHasErrors;

  const editHasErrors = Object.values(editErrors).some(Boolean);
  const saveDisabled = !editContact?.name || !editContact?.email || editHasErrors;

  return (
    <Container maxWidth="md" sx={{ mt: 4 }}>
      <h2>Contact Manager</h2>
      <Paper sx={{ p: 2, mb: 2 }}>
        <Tooltip
          title={errors.name || ""}
          open={!!tooltipOpen.name}
          arrow
          disableHoverListener
          disableFocusListener
          disableTouchListener
          placement="right"
        >
          <TextField
            label="Name"
            variant="outlined"
            fullWidth
            margin="normal"
            required
            inputProps={{ maxLength: 255 }}
            value={newContact.name}
            error={!!errors.name}
            helperText={`${newContact.name.length}/255`}
            onChange={(e) => {
              const value = e.target.value;
              setNewContact({ ...newContact, name: value });
              const v = validateContact({ ...newContact, name: value });
              setErrors(prev => ({ ...prev, name: v.name }));
              if (!v.name && tooltipOpen.name) setTooltipOpen(prev => ({ ...prev, name: false }));
            }}
            onBlur={() => {
              const v = validateContact(newContact);
              setErrors(prev => ({ ...prev, name: v.name }));
              if (v.name) showTooltip("name");
            }}
          />
        </Tooltip>

        <Tooltip
          title={errors.email || ""}
          open={!!tooltipOpen.email}
          arrow
          disableHoverListener
          disableFocusListener
          disableTouchListener
          placement="right"
        >
          <TextField
            label="Email"
            variant="outlined"
            fullWidth
            margin="normal"
            required
            inputProps={{ maxLength: 255 }}
            value={newContact.email}
            error={!!errors.email}
            helperText={`${newContact.email.length}/255`}
            onChange={(e) => {
              const value = e.target.value;
              setNewContact({ ...newContact, email: value });
              const v = validateContact({ ...newContact, email: value });
              setErrors(prev => ({ ...prev, email: v.email }));
              if (!v.email && tooltipOpen.email) setTooltipOpen(prev => ({ ...prev, email: false }));
            }}
            onBlur={() => {
              const v = validateContact(newContact);
              setErrors(prev => ({ ...prev, email: v.email }));
              if (v.email) showTooltip("email");
            }}
          />
        </Tooltip>

        <Tooltip
          title={errors.phone || ""}
          open={!!tooltipOpen.phone}
          arrow
          disableHoverListener
          disableFocusListener
          disableTouchListener
          placement="right"
        >
          <TextField
            label="Phone"
            variant="outlined"
            fullWidth
            margin="normal"
            inputProps={{ maxLength: 255 }}
            value={newContact.phone}
            error={!!errors.phone}
            helperText={`${newContact.phone.length}/255`}
            onChange={(e) => {
              const value = e.target.value;
              setNewContact({ ...newContact, phone: value });
              const v = validateContact({ ...newContact, phone: value });
              setErrors(prev => ({ ...prev, phone: v.phone }));
              if (!v.phone && tooltipOpen.phone) setTooltipOpen(prev => ({ ...prev, phone: false }));
            }}
            onBlur={() => {
              const v = validateContact(newContact);
              setErrors(prev => ({ ...prev, phone: v.phone }));
              if (v.phone) showTooltip("phone");
            }}
          />
        </Tooltip>

        <Button variant="contained" color="primary" fullWidth onClick={handleAdd} disabled={addDisabled}>
          Add Contact
        </Button>
      </Paper>

      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Name</TableCell>
              <TableCell>Email</TableCell>
              <TableCell>Phone</TableCell>
              <TableCell>Actions</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {contacts.map((contact) => (
              <TableRow key={contact.id}>
                <TableCell>{contact.name}</TableCell>
                <TableCell>{contact.email}</TableCell>
                <TableCell>{contact.phone}</TableCell>
                <TableCell>
                  <IconButton color="primary" onClick={() => handleEditClick(contact)}>
                    <Edit />
                  </IconButton>
                  <IconButton color="error" onClick={() => handleDelete(contact.id!)}>
                    <Delete />
                  </IconButton>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={open} onClose={() => setOpen(false)}>
        <DialogTitle>Edit Contact</DialogTitle>
        <DialogContent>
          <Tooltip
            title={editErrors.name || ""}
            open={!!editTooltipOpen.name}
            arrow
            disableHoverListener
            disableFocusListener
            disableTouchListener
            placement="right"
          >
            <TextField
              label="Name"
              variant="outlined"
              fullWidth
              margin="normal"
              required
              inputProps={{ maxLength: 255 }}
              value={editContact?.name || ""}
              error={!!editErrors.name}
              helperText={`${(editContact?.name || "").length}/255`}
              onChange={(e) => setEditContact((prev) => prev ? { ...prev, name: e.target.value } : null)}
              onBlur={() => {
                if (!editContact) return;
                const v = validateContact(editContact);
                setEditErrors(prev => ({ ...prev, name: v.name }));
                if (v.name) showTooltip("name", true);
              }}
            />
          </Tooltip>

          <Tooltip
            title={editErrors.email || ""}
            open={!!editTooltipOpen.email}
            arrow
            disableHoverListener
            disableFocusListener
            disableTouchListener
            placement="right"
          >
            <TextField
              label="Email"
              variant="outlined"
              fullWidth
              margin="normal"
              required
              inputProps={{ maxLength: 255 }}
              value={editContact?.email || ""}
              error={!!editErrors.email}
              helperText={`${(editContact?.email || "").length}/255`}
              onChange={(e) => setEditContact((prev) => prev ? { ...prev, email: e.target.value } : null)}
              onBlur={() => {
                if (!editContact) return;
                const v = validateContact(editContact);
                setEditErrors(prev => ({ ...prev, email: v.email }));
                if (v.email) showTooltip("email", true);
              }}
            />
          </Tooltip>

          <Tooltip
            title={editErrors.phone || ""}
            open={!!editTooltipOpen.phone}
            arrow
            disableHoverListener
            disableFocusListener
            disableTouchListener
            placement="right"
          >
            <TextField
              label="Phone"
              variant="outlined"
              fullWidth
              margin="normal"
              inputProps={{ maxLength: 255 }}
              value={editContact?.phone || ""}
              error={!!editErrors.phone}
              helperText={`${(editContact?.phone || "").length}/255`}
              onChange={(e) => setEditContact((prev) => prev ? { ...prev, phone: e.target.value } : null)}
              onBlur={() => {
                if (!editContact) return;
                const v = validateContact(editContact);
                setEditErrors(prev => ({ ...prev, phone: v.phone }));
                if (v.phone) showTooltip("phone", true);
              }}
            />
          </Tooltip>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setOpen(false)}>Cancel</Button>
          <Button variant="contained" color="primary" onClick={handleEditSave} disabled={saveDisabled}>
            Save
          </Button>
        </DialogActions>
      </Dialog>
    </Container>
  );
};

export default App;
