const getIceServers = () => {
	const servers = [
		{ urls: 'stun:stun.l.google.com:19302' },
		{ urls: 'stun:stun1.l.google.com:19302' },
	];
	const turnUrls = (import.meta.env.VITE_TURN_URL || '')
		.split(',')
		.map((url) => url.trim())
		.filter(Boolean);
	if (turnUrls.length) {
		servers.push({
			urls: turnUrls.length === 1 ? turnUrls[0] : turnUrls,
			username: import.meta.env.VITE_TURN_USERNAME || undefined,
			credential: import.meta.env.VITE_TURN_CREDENTIAL || undefined,
		});
	}
	return servers;
};

function enableNegotiation(pc, remote, send) {
	if (pc.negotiationEnabled) return;
	pc.negotiationEnabled = true;
	pc.onnegotiationneeded = async () => {
		try {
			pc.makingOffer = true;
			await pc.setLocalDescription(await pc.createOffer());
			send({ type: 'offer', target: remote, sdp: pc.localDescription.sdp });
		} catch (error) {
			console.error('Could not negotiate meeting media', error);
		} finally {
			pc.makingOffer = false;
		}
	};
}

function createPeer(remote, local, stream, send, onStream, deferNegotiation = false) {
	const pc = new RTCPeerConnection({ iceServers: getIceServers() });
	pc.polite = String(local).localeCompare(String(remote)) > 0;
	pc.makingOffer = false;
	pc.ignoreOffer = false;
	pc.pendingCandidates = [];
	stream?.getTracks().forEach((track) => pc.addTrack(track, stream));
	const fallbackStream = new MediaStream();
	pc.ontrack = (event) => {
		const media = event.streams?.[0];
		if (media) onStream(remote, media);
		else {
			fallbackStream.addTrack(event.track);
			onStream(remote, fallbackStream);
		}
	};
	if (!deferNegotiation) enableNegotiation(pc, remote, send);
	pc.onicecandidate = (event) => {
		if (!event.candidate) return;
		send({
			type: 'candidate',
			target: remote,
			candidate: event.candidate.candidate,
			sdpMid: event.candidate.sdpMid,
			sdpMLineIndex: event.candidate.sdpMLineIndex,
		});
	};
	return pc;
}

export function negotiateOffer(remote, local, stream, send, onStream) {
	const pc = createPeer(remote, local, stream, send, onStream);
	pc.createDataChannel('meeting-control');
	return pc;
}

async function addPendingCandidates(pc) {
	for (const candidate of pc.pendingCandidates) {
		try { await pc.addIceCandidate(candidate); } catch (error) {
			if (!pc.ignoreOffer) console.warn('Could not add an ICE candidate', error);
		}
	}
	pc.pendingCandidates = [];
}

export async function acceptSignal(signal, peers, local, stream, send, onStream) {
	const remote = signal.sender;
	let pc = peers.get(remote);
	if (signal.type === 'offer') {
		if (!pc || pc.connectionState === 'closed') {
			pc = createPeer(remote, local, stream, send, onStream, true);
			peers.set(remote, pc);
		}
		const collision = pc.makingOffer || pc.signalingState !== 'stable';
		pc.ignoreOffer = !pc.polite && collision;
		if (pc.ignoreOffer) return;
		if (collision) await pc.setLocalDescription({ type: 'rollback' });
		await pc.setRemoteDescription({ type: 'offer', sdp: signal.sdp });
		await pc.setLocalDescription(await pc.createAnswer());
		send({ type: 'answer', target: remote, sdp: pc.localDescription.sdp });
		enableNegotiation(pc, remote, send);
		await addPendingCandidates(pc);
	} else if (signal.type === 'answer' && pc) {
		if (pc.signalingState !== 'have-local-offer') return;
		await pc.setRemoteDescription({ type: 'answer', sdp: signal.sdp });
		await addPendingCandidates(pc);
	} else if (signal.type === 'candidate' && signal.candidate) {
		const candidate = {
			candidate: signal.candidate,
			sdpMid: signal.sdpMid,
			sdpMLineIndex: signal.sdpMLineIndex,
		};
		if (pc?.remoteDescription) {
			try { await pc.addIceCandidate(candidate); } catch (error) {
				if (!pc.ignoreOffer) console.warn('Could not add an ICE candidate', error);
			}
		} else if (pc) pc.pendingCandidates.push(candidate);
		else {
			peers.pendingByRemote ||= new Map();
			const pending = peers.pendingByRemote.get(remote) || [];
			pending.push(candidate);
			peers.pendingByRemote.set(remote, pending);
		}
	} else if (signal.type === 'leave') {
		pc?.close();
		peers.delete(remote);
		peers.pendingByRemote?.delete(remote);
	}
	if (signal.type === 'offer' && pc && peers.pendingByRemote?.has(remote)) {
		pc.pendingCandidates.push(...peers.pendingByRemote.get(remote));
		peers.pendingByRemote.delete(remote);
		await addPendingCandidates(pc);
	}
}
