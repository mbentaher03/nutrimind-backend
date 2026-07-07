import SockJS from 'sockjs-client/dist/sockjs';
import { Stomp } from '@stomp/stompjs';

let stompClient = null;

export const connectWebSocket = (userId, onNotificationReceived) => {
    const socket = new SockJS('http://localhost:8084/ws');
    stompClient = Stomp.over(socket);
    
    // Disable debug logging in production
    stompClient.debug = () => {};

    stompClient.connect({}, (frame) => {
        console.log('Connected to WebSocket: ' + frame);
        stompClient.subscribe('/topic/notifications/' + userId, (message) => {
            if (message.body) {
                onNotificationReceived(message.body);
            }
        });
    }, (error) => {
        console.error('WebSocket Error: ', error);
        // Implement reconnection logic if needed
        setTimeout(() => connectWebSocket(userId, onNotificationReceived), 5000);
    });
};

export const disconnectWebSocket = () => {
    if (stompClient !== null) {
        stompClient.disconnect();
    }
    console.log("Disconnected from WebSocket");
};
