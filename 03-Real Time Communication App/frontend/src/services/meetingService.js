import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";

const API = import.meta.env.VITE_API_URL || "http://localhost:8080";
export const googleAuthenticate = async (idToken) => {
	let response;
	try {
		response = await fetch(`${API}/api/auth/google`, {
			method: "POST",
			headers: { "Content-Type": "application/json" },
			body: JSON.stringify({ idToken }),
		});
	} catch {
		throw new Error(
			"AeroMeet backend is offline. Start “AeroMeet Backend” from VS Code Run and Debug, then try again.",
		);
	}
	if (!response.ok) {
		const body = await response.json().catch(() => ({}));
		throw new Error(
			body.detail ||
				body.message ||
				(response.status === 503
					? "Google sign-in is not configured on the backend. Start “AeroMeet Backend” from VS Code Run and Debug."
					: "Google sign-in failed. Check that both apps use the same Google Client ID and try again."),
		);
	}
	const user = await response.json();
	localStorage.setItem("aeromeet-token", user.token);
	localStorage.setItem("aeromeet-auth-provider", "google");
	localStorage.setItem("aeromeet-user", JSON.stringify(user));
	return user;
};
export const authenticate = async (mode, values) => {
	const payload =
		mode === "register"
			? values
			: { email: values.email, password: values.password };
	const response = await fetch(`${API}/api/auth/${mode}`, {
		method: "POST",
		headers: { "Content-Type": "application/json" },
		body: JSON.stringify(payload),
	});
	if (!response.ok) {
		const body = await response.json().catch(() => ({}));
		throw new Error(body.message || `Unable to ${mode}`);
	}
	const user = await response.json();
	localStorage.setItem("aeromeet-token", user.token);
	localStorage.setItem("aeromeet-user", JSON.stringify(user));
	return user;
};
export const createRoom = async (name) => {
	const response = await fetch(`${API}/api/rooms`, {
		method: "POST",
		headers: {
			"Content-Type": "application/json",
			Authorization: `Bearer ${localStorage.getItem("aeromeet-token") || ""}`,
		},
		body: JSON.stringify({ name }),
	});
	if (!response.ok) throw new Error("Could not create a meeting room");
	return response.json();
};
export const loadMessages = async (roomId) => {
	const response = await fetch(`${API}/api/rooms/${roomId}/messages`, {
		headers: {
			Authorization: `Bearer ${localStorage.getItem("aeromeet-token") || ""}`,
		},
	});
	if (!response.ok) throw new Error("Could not load meeting messages");
	return response.json();
};
export const getRoom = async (roomId) => {
	const response = await fetch(
		`${API}/api/rooms/${encodeURIComponent(roomId)}`,
		{
			headers: {
				Authorization: `Bearer ${localStorage.getItem("aeromeet-token") || ""}`,
			},
		},
	);
	if (!response.ok) {
		if (response.status === 401 || response.status === 403)
			throw new Error("Google sign-in expired or room access was denied");
		if (response.status === 404) throw new Error("Meeting room was not found");
		throw new Error(`Room lookup failed (${response.status})`);
	}
	return response.json();
};
export const getFiles = async (roomId) => {
	const response = await fetch(
		`${API}/api/rooms/${encodeURIComponent(roomId)}/files`,
		{
			headers: {
				Authorization: `Bearer ${localStorage.getItem("aeromeet-token") || ""}`,
			},
		},
	);
	if (!response.ok) throw new Error("Could not load shared files");
	return response.json();
};
export const uploadFile = async (roomId, file) => {
	const form = new FormData();
	form.append("file", file);
	const response = await fetch(
		`${API}/api/rooms/${encodeURIComponent(roomId)}/files`,
		{
			method: "POST",
			headers: {
				Authorization: `Bearer ${localStorage.getItem("aeromeet-token") || ""}`,
			},
			body: form,
		},
	);
	if (!response.ok) {
		const body = await response.json().catch(() => ({}));
		throw new Error(body.message || "Upload failed");
	}
	return response.json();
};
export const downloadFile = async (roomId, file) => {
	const response = await fetch(
		`${API}/api/rooms/${encodeURIComponent(roomId)}/files/${file.id}`,
		{
			headers: {
				Authorization: `Bearer ${localStorage.getItem("aeromeet-token") || ""}`,
			},
		},
	);
	if (!response.ok) throw new Error("Download failed");
	const url = URL.createObjectURL(await response.blob()),
		link = document.createElement("a");
	link.href = url;
	link.download = file.originalName;
	link.click();
	URL.revokeObjectURL(url);
};
export function connectRoom(roomId, onMessage, onState) {
	const client = new Client({
		webSocketFactory: () => new SockJS(`${API}/ws`),
		connectHeaders: {
			Authorization: `Bearer ${localStorage.getItem("aeromeet-token") || ""}`,
		},
		reconnectDelay: 3000,
		onConnect: () => {
			onState?.(true);
			client.subscribe(`/topic/rooms/${roomId}`, (frame) =>
				onMessage(JSON.parse(frame.body)),
			);
			client.subscribe(`/user/queue/rooms/${roomId}`, (frame) =>
				onMessage(JSON.parse(frame.body)),
			);
			client.publish({
				destination: `/app/rooms/${roomId}/signal`,
				body: JSON.stringify({ type: "join" }),
			});
		},
		onWebSocketClose: () => onState?.(false),
		onStompError: () => onState?.(false),
	});
	client.activate();
	return {
		publish: (body) =>
			client.publish({
				destination: `/app/rooms/${roomId}/message`,
				body: JSON.stringify(body),
			}),
		signal: (body) =>
			client.publish({
				destination: `/app/rooms/${roomId}/signal`,
				body: JSON.stringify(body),
			}),
		close: () => client.deactivate(),
	};
}
