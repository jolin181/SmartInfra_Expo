import { useState, useRef, useEffect } from 'react';
import { MessageCircle, X, Send, Loader2 } from 'lucide-react';
import { api } from '../../lib/api';

interface Message {
  role: 'user' | 'assistant';
  content: string;
}

export default function ChatWidget() {
  const [open, setOpen] = useState(false);
  const [messages, setMessages] = useState<Message[]>([
    { role: 'assistant', content: 'Hi! I\'m the SmartInfra AI Assistant. Ask me anything about infrastructure assets, complaints, or civic services.' }
  ]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const messagesEndRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  async function handleSend() {
    const text = input.trim();
    if (!text || loading) return;

    const userMsg: Message = { role: 'user', content: text };
    const updated = [...messages, userMsg];
    setMessages(updated);
    setInput('');
    setLoading(true);

    try {
      const chatHistory = updated.filter((_, i) => i > 0).map(m => ({ role: m.role, content: m.content }));
      const res = await api.chat(chatHistory);
      setMessages(prev => [...prev, { role: 'assistant', content: res.reply }]);
    } catch {
      setMessages(prev => [...prev, { role: 'assistant', content: 'Sorry, something went wrong. Please try again.' }]);
    } finally {
      setLoading(false);
    }
  }

  if (!open) {
    return (
      <button
        onClick={() => setOpen(true)}
        className="fixed z-50 rounded-full p-4 text-white transition-all hover:scale-110 active:scale-95"
        style={{
          bottom: '24px',
          left: '24px',
          background: '#007AFF',
          boxShadow: '0 4px 20px rgba(0,122,255,0.4), 0 2px 8px rgba(0,0,0,0.1)',
        }}
      >
        <MessageCircle className="w-6 h-6" />
      </button>
    );
  }

  return (
    <div className="fixed z-50 flex flex-col overflow-hidden"
      style={{
        bottom: '24px',
        left: '24px',
        width: '380px',
        height: '500px',
        background: 'rgba(255,255,255,0.92)',
        backdropFilter: 'blur(40px) saturate(200%)',
        WebkitBackdropFilter: 'blur(40px) saturate(200%)',
        border: '0.5px solid rgba(0,0,0,0.08)',
        borderRadius: '20px',
        boxShadow: '0 16px 56px rgba(0,0,0,0.14), 0 4px 12px rgba(0,0,0,0.06)',
      }}
    >
      {/* Header */}
      <div className="flex items-center justify-between px-4 py-3" style={{ borderBottom: '0.5px solid rgba(0,0,0,0.06)' }}>
        <div className="flex items-center gap-2">
          <div className="w-2 h-2 bg-emerald-500 rounded-full animate-pulse" />
          <span className="text-sm font-semibold" style={{ color: '#1C1C1E' }}>SmartInfra AI</span>
        </div>
        <button onClick={() => setOpen(false)} className="text-gray-400 hover:text-gray-600 transition-colors">
          <X className="w-5 h-5" />
        </button>
      </div>

      {/* Messages */}
      <div className="flex-1 overflow-y-auto p-4 space-y-3">
        {messages.map((msg, i) => (
          <div key={i} className={`flex ${msg.role === 'user' ? 'justify-end' : 'justify-start'}`}>
            <div
              className={`max-w-[80%] px-3.5 py-2.5 text-sm whitespace-pre-wrap ${
                msg.role === 'user'
                  ? 'text-white'
                  : ''
              }`}
              style={msg.role === 'user'
                ? { background: '#007AFF', borderRadius: '18px 18px 4px 18px', boxShadow: '0 2px 8px rgba(0,122,255,0.25)' }
                : { background: 'rgba(0,0,0,0.04)', borderRadius: '18px 18px 18px 4px', color: '#1C1C1E' }
              }
            >
              {msg.content}
            </div>
          </div>
        ))}
        {loading && (
          <div className="flex justify-start">
            <div className="px-4 py-3" style={{ background: 'rgba(0,0,0,0.05)', borderRadius: '18px 18px 18px 4px' }}>
              <Loader2 className="w-4 h-4 text-emerald-500 animate-spin" />
            </div>
          </div>
        )}
        <div ref={messagesEndRef} />
      </div>

      {/* Input */}
      <div className="p-3" style={{ borderTop: '0.5px solid rgba(0,0,0,0.06)' }}>
        <form
          onSubmit={(e) => { e.preventDefault(); handleSend(); }}
          className="flex items-center gap-2"
        >
          <input
            type="text"
            value={input}
            onChange={(e) => setInput(e.target.value)}
            placeholder="Ask about infrastructure..."
            className="flex-1 px-3.5 py-2.5 text-sm focus:outline-none"
            style={{ background: 'rgba(0,0,0,0.04)', border: '0.5px solid rgba(0,0,0,0.08)', borderRadius: '12px', color: '#1C1C1E' }}
            disabled={loading}
          />
          <button
            type="submit"
            disabled={loading || !input.trim()}
            className="disabled:opacity-50 text-white p-2.5 transition-all active:scale-90"
            style={{ borderRadius: '50px', background: '#007AFF', boxShadow: '0 2px 8px rgba(0,122,255,0.3)' }}
          >
            <Send className="w-4 h-4" />
          </button>
        </form>
      </div>
    </div>
  );
}
