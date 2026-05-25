import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

export class StompClient {
  private client: Client;
  private onMessageCallback?: (message: string) => void;

  constructor(url: string, token: string) {
    this.client = new Client({
      webSocketFactory: () => new SockJS(`${url}?token=${token}`),
      reconnectDelay: 5000,
      heartbeatIncoming: 25000,
      heartbeatOutgoing: 25000,
      onConnect: () => {
        console.log('STOMP Connected');
        this.client.subscribe('/user/topic/speech', (message) => {
          if (this.onMessageCallback) {
            this.onMessageCallback(message.body);
          }
        });
      },
      onStompError: (frame) => {
        console.error('STOMP Error:', frame.headers['message']);
      },
    });
  }

  connect() {
    this.client.activate();
  }

  disconnect() {
    this.client.deactivate();
  }

  send(destination: string, body: string) {
    if (this.client.connected) {
      this.client.publish({ destination, body });
    }
  }

  onMessage(callback: (message: string) => void) {
    this.onMessageCallback = callback;
  }
}