import React, { useState, useEffect, useMemo } from 'react';

// Lightweight inline SVG icon wrapper to prevent React 19 / ESM forwardRef bundler issues
const createIcon = (paths, filled = false) => ({ size = 18, className = '', fill, ...props }) => (
  <svg
    xmlns="http://www.w3.org/2000/svg"
    width={size}
    height={size}
    viewBox="0 0 24 24"
    fill={fill || (filled ? 'currentColor' : 'none')}
    stroke="currentColor"
    strokeWidth="2"
    strokeLinecap="round"
    strokeLinejoin="round"
    className={className}
    {...props}
  >
    {paths}
  </svg>
);

const Users = createIcon(<><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M22 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></>);
const Search = createIcon(<><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></>);
const Menu = createIcon(<><line x1="4" x2="20" y1="12" y2="12"/><line x1="4" x2="20" y1="6" y2="6"/><line x1="4" x2="20" y1="18" y2="18"/></>);
const X = createIcon(<><path d="M18 6 6 18"/><path d="m6 6 12 12"/></>);
const RefreshCw = createIcon(<><path d="M3 12a9 9 0 0 1 9-9 9.75 9.75 0 0 1 6.74 2.74L21 8"/><path d="M21 3v5h-5"/><path d="M21 12a9 9 0 0 1-9 9 9.75 9.75 0 0 1-6.74-2.74L3 16"/><path d="M8 16H3v5"/></>);
const Copy = createIcon(<><rect width="14" height="14" x="8" y="8" rx="2" ry="2"/><path d="M4 16c-1.1 0-2-.9-2-2V4c0-1.1.9-2 2-2h10c1.1 0 2 .9 2 2"/></>);
const Eye = createIcon(<><path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7Z"/><circle cx="12" cy="12" r="3"/></>);
const EyeOff = createIcon(<><path d="M9.88 9.88a3 3 0 1 0 4.24 4.24"/><path d="M10.73 5.08A10.43 10.43 0 0 1 12 5c7 0 10 7 10 7a13.16 13.16 0 0 1-1.67 2.68"/><path d="M6.61 6.61A13.526 13.526 0 0 0 2 12s3 7 10 7a9.74 9.74 0 0 0 5.39-1.61"/><line x1="2" x2="22" y1="2" y2="22"/></>);
const Check = createIcon(<><path d="M20 6 9 17l-5-5"/></>);
const CheckCircle2 = createIcon(<><circle cx="12" cy="12" r="10"/><path d="m9 12 2 2 4-4"/></>);
const Zap = createIcon(<><polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/></>);
const ClipboardList = createIcon(<><rect width="8" height="4" x="8" y="2" rx="1" ry="1"/><path d="M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2"/><path d="M12 11h4"/><path d="M12 16h4"/><path d="M8 11h.01"/><path d="M8 16h.01"/></>);
const Clock = createIcon(<><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></>);
const ExternalLink = createIcon(<><path d="M15 3h6v6"/><path d="M10 14 21 3"/><path d="M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6"/></>);
const Filter = createIcon(<><polygon points="22 3 2 3 10 12.46 10 19 14 21 14 12.46 22 3"/></>);
const MessageSquare = createIcon(<><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></>);
const BarChart3 = createIcon(<><path d="M3 3v18h18"/><path d="M18 17V9"/><path d="M13 17V5"/><path d="M8 17v-3"/></>);
const TrendingUp = createIcon(<><polyline points="22 7 13.5 15.5 8.5 10.5 2 17"/><polyline points="16 7 22 7 22 13"/></>);
const Hash = createIcon(<><line x1="4" x2="20" y1="9" y2="9"/><line x1="4" x2="20" y1="15" y2="15"/><line x1="10" x2="8" y1="3" y2="21"/><line x1="16" x2="14" y1="3" y2="21"/></>);
const Info = createIcon(<><circle cx="12" cy="12" r="10"/><path d="M12 16v-4"/><path d="M12 8h.01"/></>);
const ChevronRight = createIcon(<><path d="m9 18 6-6-6-6"/></>);
const UserX = createIcon(<><path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><line x1="17" x2="22" y1="8" y2="13"/><line x1="22" x2="17" y1="8" y2="13"/></>);
const Ticket = createIcon(<><path d="M2 9a3 3 0 0 1 0 6v2a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-2a3 3 0 0 1 0-6V7a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2Z"/><path d="M13 5v2"/><path d="M13 17v2"/><path d="M13 11v2"/></>);
const Activity = createIcon(<><path d="M22 12h-4l-3 9L9 3l-3 9H2"/></>);
const Palette = createIcon(<><circle cx="13.5" cy="6.5" r=".5" fill="currentColor"/><circle cx="17.5" cy="10.5" r=".5" fill="currentColor"/><circle cx="8.5" cy="7.5" r=".5" fill="currentColor"/><circle cx="6.5" cy="12.5" r=".5" fill="currentColor"/><path d="M12 2C6.5 2 2 6.5 2 12s4.5 10 10 10c.926 0 1.648-.746 1.648-1.688 0-.437-.18-.835-.437-1.125-.29-.289-.438-.652-.438-1.125a1.64 1.64 0 0 1 1.668-1.668h1.996c3.051 0 5.555-2.503 5.555-5.554C21.965 6.012 17.461 2 12 2z"/></>);
const ImageIcon = createIcon(<><rect width="18" height="18" x="3" y="3" rx="2" ry="2"/><circle cx="9" cy="9" r="2"/><path d="m21 15-3.086-3.086a2 2 0 0 0-2.828 0L6 21"/></>);
const Code = createIcon(<><polyline points="16 18 22 12 16 6"/><polyline points="8 6 2 12 8 18"/></>);
const Code2 = createIcon(<><path d="m18 16 4-4-4-4"/><path d="m6 8-4 4 4 4"/><path d="m14.5 4-5 16"/></>);
const Sparkles = createIcon(<><path d="m12 3-1.912 5.813a2 2 0 0 1-1.275 1.275L3 12l5.813 1.912a2 2 0 0 1 1.275 1.275L12 21l1.912-5.813a2 2 0 0 1 1.275-1.275L21 12l-5.813-1.912a2 2 0 0 1-1.275-1.275L12 3Z"/><path d="M5 3v4"/><path d="M19 17v4"/><path d="M3 5h4"/><path d="M17 19h4"/></>);
const Download = createIcon(<><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" x2="12" y1="15" y2="3"/></>);
const Plus = createIcon(<><path d="M5 12h14"/><path d="M12 5v14"/></>);
const Trash2 = createIcon(<><path d="M3 6h18"/><path d="M19 6v14c0 1-1 2-2 2H7c-1 0-2-1-2-2V6"/><path d="M8 6V4c0-1 1-2 2-2h4c1 0 2 1 2 2v2"/><line x1="10" x2="10" y1="11" y2="17"/><line x1="14" x2="14" y1="11" y2="17"/></>);
const Smartphone = createIcon(<><rect width="14" height="20" x="5" y="2" rx="2" ry="2"/><path d="M12 18h.01"/></>);
const Layers = createIcon(<><polygon points="12 2 2 7 12 12 22 7 12 2"/><polyline points="2 17 12 22 22 17"/><polyline points="2 12 12 17 22 12"/></>);
const Type = createIcon(<><polyline points="4 7 4 4 20 4 20 7"/><line x1="9" x2="15" y1="20" y2="20"/><line x1="12" x2="12" y1="4" y2="20"/></>);
const Square = createIcon(<><rect width="18" height="18" x="3" y="3" rx="2"/></>);
const Minus = createIcon(<><path d="M5 12h14"/></>);
const MousePointerClick = createIcon(<><path d="m9 9 5 12 1.8-5.2L21 14Z"/><path d="M7.2 2.2 8 5.1"/><path d="m5.1 8-2.9-.8"/><path d="M14 4.1 12 6"/><path d="m6 12-1.9 2"/></>);
const LayoutTemplate = createIcon(<><rect width="18" height="7" x="3" y="3" rx="1"/><rect width="9" height="7" x="3" y="14" rx="1"/><rect width="5" height="7" x="16" y="14" rx="1"/></>);
const Settings2 = createIcon(<><path d="M20 7h-9"/><path d="M14 17H5"/><circle cx="17" cy="17" r="3"/><circle cx="7" cy="7" r="3"/></>);
const AlignLeft = createIcon(<><line x1="21" x2="3" y1="6" y2="6"/><line x1="15" x2="3" y1="12" y2="12"/><line x1="17" x2="3" y1="18" y2="18"/></>);
const AlignCenter = createIcon(<><line x1="21" x2="3" y1="6" y2="6"/><line x1="17" x2="7" y1="12" y2="12"/><line x1="19" x2="5" y1="18" y2="18"/></>);
const AlignRight = createIcon(<><line x1="21" x2="3" y1="6" y2="6"/><line x1="21" x2="9" y1="12" y2="12"/><line x1="21" x2="7" y1="18" y2="18"/></>);
const Receipt = createIcon(<><path d="M4 2v20l2-1 2 1 2-1 2 1 2-1 2 1 2-1 2 1V2l-2 1-2-1-2 1-2-1-2 1-2-1-2 1Z"/><path d="M16 8h-6a2 2 0 1 0 0 4h4a2 2 0 1 1 0 4H8"/><path d="M12 17.5v-11"/></>);
const CalendarCheck = createIcon(<><rect width="18" height="18" x="3" y="4" rx="2" ry="2"/><line x1="16" x2="16" y1="2" y2="6"/><line x1="8" x2="8" y1="2" y2="6"/><line x1="3" x2="21" y1="10" y2="10"/><path d="m9 16 2 2 4-4"/></>);
const ArrowUp = createIcon(<><path d="m5 12 7-7 7 7"/><path d="M12 19V5"/></>);
const ArrowDown = createIcon(<><path d="M12 5v14"/><path d="m19 12-7 7-7-7"/></>);

// ============================================================================
// FLEX STUDIO PRESET TEMPLATES
// ============================================================================
const FLEX_STUDIO_TEMPLATES = {
  booking: {
    name: 'ยืนยันการจอง V-MOVE',
    icon: CalendarCheck,
    bubbleSize: 'mega',
    header: {
      enabled: true,
      bgColor: '#2563EB',
      paddingAll: '16px',
      components: [
        { id: 'bh1', type: 'text', text: '🎯 ยืนยันการจองกิจกรรม', weight: 'bold', size: 'xs', color: '#DBEAFE', align: 'start' },
        { id: 'bh2', type: 'text', text: 'ตักบาตรพระ 10,000 รูป', weight: 'bold', size: 'xl', color: '#FFFFFF', align: 'start', margin: 'xs' }
      ]
    },
    hero: {
      enabled: false,
      url: 'https://images.unsplash.com/photo-1554118811-1e0d58224f24?auto=format&fit=crop&w=800&q=80',
      aspectRatio: '20:13',
      aspectMode: 'cover'
    },
    body: {
      enabled: true,
      bgColor: '#FFFFFF',
      paddingAll: '20px',
      components: [
        { id: 'bb1', type: 'text', text: 'คุณสมชาย ใจดี (ชุดสังฆทาน)', weight: 'bold', size: 'md', color: '#111827', align: 'start', wrap: true },
        { id: 'bb2', type: 'text', text: '☎️ เบอร์โทร: 081-234-5678\n🔔 ออกเดินทางเวลา: 05:30 น.\n🚗 จุดขึ้นรถบัส: วิหารคด 1 เสา B2', size: 'sm', color: '#4B5563', align: 'start', margin: 'md', wrap: true },
        { id: 'bb3', type: 'separator', margin: 'lg', color: '#E5E7EB' },
        { id: 'bb4', type: 'text', text: '⏰ กรุณามาก่อนเวลาออกเดินทางอย่างน้อย 30 นาที หากไม่สะดวกกรุณาแจ้งยกเลิกล่วงหน้า', size: 'xs', color: '#E11D48', align: 'start', margin: 'md', wrap: true }
      ]
    },
    footer: {
      enabled: true,
      bgColor: '#F8FAFC',
      paddingAll: '16px',
      components: [
        { id: 'bf1', type: 'button', style: 'primary', color: '#2563EB', height: 'md', label: 'ตรวจสอบข้อมูลการเดินทาง', actionType: 'uri', actionValue: 'https://line.me' }
      ]
    }
  },
  promo: {
    name: 'โปรโมชั่น & ส่วนลด',
    icon: Sparkles,
    bubbleSize: 'mega',
    header: {
      enabled: true,
      bgColor: '#06C755',
      paddingAll: '16px',
      components: [
        { id: 'h1', type: 'text', text: 'FLASH SALE ⚡️', weight: 'bold', size: 'sm', color: '#FFFFFF', align: 'start' },
        { id: 'h2', type: 'text', text: 'ลดสูงสุด 50% เฉพาะวันนี้!', weight: 'bold', size: 'xl', color: '#FFFFFF', align: 'start', margin: 'xs' }
      ]
    },
    hero: {
      enabled: true,
      url: 'https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?auto=format&fit=crop&w=800&q=80',
      aspectRatio: '20:13',
      aspectMode: 'cover'
    },
    body: {
      enabled: true,
      bgColor: '#FFFFFF',
      paddingAll: '20px',
      components: [
        { id: 'b1', type: 'text', text: 'คูปองส่วนลดพิเศษสำหรับสมาชิก', weight: 'bold', size: 'lg', color: '#111827', align: 'start', wrap: true },
        { id: 'b2', type: 'text', text: 'กรอกโค้ด LINE50 เพื่อรับส่วนลดทันทีเมื่อช้อปครบ 500 บาทขึ้นไป สินค้ามีจำนวนจำกัด', size: 'sm', color: '#6B7280', align: 'start', margin: 'md', wrap: true },
        { id: 'b3', type: 'separator', margin: 'lg', color: '#E5E7EB' },
        { id: 'b4', type: 'text', text: 'โค้ดส่วนลด: LINE50', weight: 'bold', size: 'md', color: '#06C755', align: 'center', margin: 'lg' }
      ]
    },
    footer: {
      enabled: true,
      bgColor: '#FFFFFF',
      paddingAll: '16px',
      components: [
        { id: 'f1', type: 'button', style: 'primary', color: '#06C755', height: 'md', label: 'เก็บคูปองเลย', actionType: 'uri', actionValue: 'https://line.me' },
        { id: 'f2', type: 'button', style: 'secondary', color: '#F3F4F6', height: 'sm', label: 'ดูรายละเอียดเงื่อนไข', actionType: 'message', actionValue: 'เงื่อนไขคูปอง LINE50', margin: 'sm' }
      ]
    }
  },
  receipt: {
    name: 'ใบเสร็จ / อนุโมทนา',
    icon: Receipt,
    bubbleSize: 'mega',
    header: {
      enabled: true,
      bgColor: '#1E293B',
      paddingAll: '20px',
      components: [
        { id: 'rh1', type: 'text', text: 'CONFIRMATION RECEIPT', weight: 'bold', size: 'xs', color: '#94A3B8', align: 'start' },
        { id: 'rh2', type: 'text', text: 'บันทึกข้อมูลสำเร็จ ✓', weight: 'bold', size: 'xl', color: '#34D399', align: 'start', margin: 'xs' }
      ]
    },
    hero: {
      enabled: false,
      url: 'https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?auto=format&fit=crop&w=800&q=80',
      aspectRatio: '20:13',
      aspectMode: 'cover'
    },
    body: {
      enabled: true,
      bgColor: '#FFFFFF',
      paddingAll: '20px',
      components: [
        { id: 'rb1', type: 'text', text: 'รายการลงทะเบียน #VM-202689', weight: 'bold', size: 'md', color: '#111827', align: 'start' },
        { id: 'rb2', type: 'text', text: 'วันที่: 29 พ.ย. 2026 • 09:10 น.', size: 'xs', color: '#6B7280', align: 'start', margin: 'xs' },
        { id: 'rb3', type: 'separator', margin: 'lg', color: '#E5E7EB' },
        { id: 'rb4', type: 'text', text: 'จำนวนที่นั่ง: 2 ท่าน', weight: 'bold', size: 'xl', color: '#111827', align: 'end', margin: 'lg' },
        { id: 'rb5', type: 'text', text: 'ระบบได้บันทึกข้อมูลการเดินทางของท่านเรียบร้อยแล้ว ขอบคุณและอนุโมทนาบุญครับ', size: 'xs', color: '#6B7280', align: 'start', margin: 'md', wrap: true }
      ]
    },
    footer: {
      enabled: true,
      bgColor: '#F8FAFC',
      paddingAll: '16px',
      components: [
        { id: 'rf1', type: 'button', style: 'primary', color: '#1E293B', height: 'sm', label: 'เปิดดูรายละเอียดเพิ่มเติม', actionType: 'uri', actionValue: 'https://line.me' }
      ]
    }
  }
};

const generateFlexBubbleJSON = (state) => {
  const mapComponent = (comp) => {
    if (comp.type === 'text') {
      const obj = {
        type: 'text',
        text: comp.text || ' ',
        size: comp.size || 'md',
        color: comp.color || '#111827',
        align: comp.align || 'start',
        wrap: comp.wrap !== false,
      };
      if (comp.weight === 'bold') obj.weight = 'bold';
      if (comp.margin && comp.margin !== 'none') obj.margin = comp.margin;
      return obj;
    }
    if (comp.type === 'button') {
      const action = comp.actionType === 'uri'
        ? { type: 'uri', label: comp.label || 'Button', uri: comp.actionValue || 'https://line.me' }
        : comp.actionType === 'postback'
        ? { type: 'postback', label: comp.label || 'Button', data: comp.actionValue || 'action=buy' }
        : { type: 'message', label: comp.label || 'Button', text: comp.actionValue || comp.label || 'Hello' };

      const obj = {
        type: 'button',
        style: comp.style || 'primary',
        height: comp.height || 'md',
        action
      };
      if (comp.color) obj.color = comp.color;
      if (comp.margin && comp.margin !== 'none') obj.margin = comp.margin;
      return obj;
    }
    if (comp.type === 'separator') {
      const obj = {
        type: 'separator',
        color: comp.color || '#E5E7EB'
      };
      if (comp.margin && comp.margin !== 'none') obj.margin = comp.margin;
      return obj;
    }
    if (comp.type === 'spacer') {
      return {
        type: 'spacer',
        size: comp.size || 'md'
      };
    }
    if (comp.type === 'image') {
      const obj = {
        type: 'image',
        url: comp.url || 'https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?auto=format&fit=crop&w=800&q=80',
        size: comp.size || 'full',
        aspectRatio: comp.aspectRatio || '20:13',
        aspectMode: comp.aspectMode || 'cover'
      };
      if (comp.margin && comp.margin !== 'none') obj.margin = comp.margin;
      return obj;
    }
    return null;
  };

  const bubble = {
    type: 'bubble',
    size: state.bubbleSize || 'mega'
  };

  if (state.header.enabled && state.header.components.length > 0) {
    bubble.header = {
      type: 'box',
      layout: 'vertical',
      backgroundColor: state.header.bgColor || '#FFFFFF',
      paddingAll: state.header.paddingAll || '16px',
      contents: state.header.components.map(mapComponent).filter(Boolean)
    };
  }

  if (state.hero.enabled && state.hero.url) {
    bubble.hero = {
      type: 'image',
      url: state.hero.url,
      size: 'full',
      aspectRatio: state.hero.aspectRatio || '20:13',
      aspectMode: state.hero.aspectMode || 'cover'
    };
  }

  if (state.body.enabled && state.body.components.length > 0) {
    bubble.body = {
      type: 'box',
      layout: 'vertical',
      backgroundColor: state.body.bgColor || '#FFFFFF',
      paddingAll: state.body.paddingAll || '20px',
      contents: state.body.components.map(mapComponent).filter(Boolean)
    };
  }

  if (state.footer.enabled && state.footer.components.length > 0) {
    bubble.footer = {
      type: 'box',
      layout: 'vertical',
      backgroundColor: state.footer.bgColor || '#FFFFFF',
      paddingAll: state.footer.paddingAll || '16px',
      contents: state.footer.components.map(mapComponent).filter(Boolean)
    };
  }

  return bubble;
};

// ============================================================================
// LIVE LINE SIMULATOR PREVIEW COMPONENT
// ============================================================================
const LinePreviewRenderer = ({ design, altText, onSelectElement, selectedId, activeSection }) => {
  const sizeClassMap = {
    xxs: 'text-[11px] leading-[1.35]',
    xs: 'text-[12px] leading-[1.4]',
    sm: 'text-[13px] leading-[1.45]',
    md: 'text-[14px] leading-[1.5]',
    lg: 'text-[16px] leading-[1.4]',
    xl: 'text-[19px] leading-[1.35]',
    xxl: 'text-[22px] leading-[1.3]',
    '3xl': 'text-[26px] leading-[1.25]'
  };

  const marginClassMap = {
    none: 'mt-0',
    xs: 'mt-1',
    sm: 'mt-2',
    md: 'mt-3',
    lg: 'mt-4',
    xl: 'mt-6',
    xxl: 'mt-8'
  };

  const alignClassMap = {
    start: 'text-left',
    center: 'text-center',
    end: 'text-right'
  };

  const aspectRatioMap = {
    '1:1': 'aspect-square',
    '20:13': 'aspect-[20/13]',
    '16:9': 'aspect-video',
    '4:3': 'aspect-[4/3]',
    '3:1': 'aspect-[3/1]'
  };

  const renderComponent = (comp, sectionKey) => {
    const isSelected = selectedId === comp.id;
    const wrapperBase = `relative group cursor-pointer transition-all rounded ${
      isSelected ? 'ring-2 ring-[#06C755] ring-offset-1' : 'hover:ring-1 hover:ring-[#06C755]/50'
    } ${marginClassMap[comp.margin || 'none']}`;

    if (comp.type === 'text') {
      return (
        <div
          key={comp.id}
          onClick={(e) => { e.stopPropagation(); onSelectElement(sectionKey, comp.id); }}
          className={`${wrapperBase} ${sizeClassMap[comp.size || 'md']} ${alignClassMap[comp.align || 'start']} ${
            comp.weight === 'bold' ? 'font-bold' : 'font-normal'
          } ${comp.wrap === false ? 'truncate' : 'whitespace-pre-line break-words'}`}
          style={{ color: comp.color || '#111827' }}
        >
          {comp.text || 'ข้อความว่าง'}
        </div>
      );
    }

    if (comp.type === 'button') {
      const heightClass = comp.height === 'sm' ? 'py-2 text-xs' : 'py-2.5 text-sm';
      let btnStyle = {};
      const btnClasses = `w-full rounded-md font-semibold flex items-center justify-center gap-1.5 transition-opacity active:opacity-80 ${heightClass}`;

      if (comp.style === 'primary') {
        btnStyle = { backgroundColor: comp.color || '#06C755', color: '#FFFFFF' };
      } else if (comp.style === 'secondary') {
        btnStyle = { backgroundColor: comp.color || '#F3F4F6', color: '#1F2937' };
      } else {
        btnStyle = { backgroundColor: 'transparent', color: comp.color || '#2563EB' };
      }

      return (
        <div
          key={comp.id}
          onClick={(e) => { e.stopPropagation(); onSelectElement(sectionKey, comp.id); }}
          className={wrapperBase}
        >
          <div className={btnClasses} style={btnStyle}>
            <span>{comp.label || 'ปุ่มกด'}</span>
          </div>
        </div>
      );
    }

    if (comp.type === 'separator') {
      return (
        <div
          key={comp.id}
          onClick={(e) => { e.stopPropagation(); onSelectElement(sectionKey, comp.id); }}
          className={`${wrapperBase} py-1`}
        >
          <div className="w-full h-[1px]" style={{ backgroundColor: comp.color || '#E5E7EB' }} />
        </div>
      );
    }

    if (comp.type === 'spacer') {
      const spacerH = { xs: 'h-2', sm: 'h-3', md: 'h-4', lg: 'h-6', xl: 'h-8', xxl: 'h-12' }[comp.size || 'md'];
      return (
        <div
          key={comp.id}
          onClick={(e) => { e.stopPropagation(); onSelectElement(sectionKey, comp.id); }}
          className={`${wrapperBase} ${spacerH} bg-slate-100/40 border border-dashed border-slate-300/60 flex items-center justify-center`}
        >
          <span className="text-[9px] text-slate-400 uppercase tracking-wider">Spacer ({comp.size || 'md'})</span>
        </div>
      );
    }

    if (comp.type === 'image') {
      return (
        <div
          key={comp.id}
          onClick={(e) => { e.stopPropagation(); onSelectElement(sectionKey, comp.id); }}
          className={`${wrapperBase} overflow-hidden rounded-md`}
        >
          <img
            src={comp.url}
            alt="Flex block"
            className={`w-full ${aspectRatioMap[comp.aspectRatio || '20:13']} ${
              comp.aspectMode === 'fit' ? 'object-contain bg-slate-100' : 'object-cover'
            }`}
            onError={(e) => {
              e.target.src = 'https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=800&q=80';
            }}
          />
        </div>
      );
    }

    return null;
  };

  const bubbleWidthClass = {
    nano: 'max-w-[160px]',
    micro: 'max-w-[200px]',
    kilo: 'max-w-[260px]',
    mega: 'max-w-[300px]',
    giga: 'max-w-[330px]'
  }[design.bubbleSize || 'mega'];

  return (
    <div className="flex flex-col items-center justify-center w-full h-full py-4 px-2 select-none">
      {/* Phone Frame */}
      <div className="w-[360px] max-w-full bg-[#849EBF] rounded-[38px] p-2.5 shadow-2xl border-[6px] border-slate-800 flex flex-col h-[660px] max-h-[82vh] overflow-hidden relative">
        {/* Top Notch & Status Bar */}
        <div className="bg-[#232D3F] text-white px-5 pt-2 pb-2.5 rounded-t-[26px] flex flex-col gap-1.5 shrink-0">
          <div className="flex justify-between items-center text-[10px] opacity-80 font-medium">
            <span>09:10</span>
            <div className="w-16 h-3.5 bg-black rounded-full" />
            <span>5G 100%</span>
          </div>
          <div className="flex items-center justify-between pt-0.5">
            <div className="flex items-center gap-2">
              <div className="w-7 h-7 rounded-full bg-[#06C755] flex items-center justify-center font-bold text-white text-[11px] shadow">
                OA
              </div>
              <div>
                <div className="text-xs font-semibold leading-tight flex items-center gap-1">
                  V-MOVE Official
                  <span className="inline-flex w-3 h-3 bg-[#06C755] rounded-full text-[8px] items-center justify-center">✓</span>
                </div>
                <div className="text-[9px] text-slate-300">บัญชีทางการ</div>
              </div>
            </div>
            <span className="text-[9px] bg-white/10 px-2 py-0.5 rounded-full text-slate-200">
              Preview
            </span>
          </div>
        </div>

        {/* Chat Area */}
        <div className="flex-1 overflow-y-auto p-3 space-y-2.5 bg-[#8CABD9] custom-scrollbar">
          <div className="flex justify-center">
            <span className="bg-black/20 text-white text-[9px] px-2.5 py-0.5 rounded-full backdrop-blur-sm">
              วันนี้
            </span>
          </div>

          {/* Push Notification AltText Preview */}
          <div className="bg-white/90 backdrop-blur-sm rounded-xl p-2 shadow-sm border border-white/40 flex items-start gap-2">
            <div className="w-5 h-5 rounded-md bg-[#06C755] text-white flex items-center justify-center shrink-0 mt-0.5">
              <MessageSquare className="w-3 h-3" />
            </div>
            <div className="min-w-0 flex-1">
              <div className="text-[9px] font-semibold text-slate-500">ข้อความแจ้งเตือน (altText)</div>
              <div className="text-[11px] text-slate-800 truncate font-medium">{altText || 'คุณได้รับข้อความใหม่'}</div>
            </div>
          </div>

          {/* Bubble Container */}
          <div className="flex items-start gap-2">
            <div className="w-7 h-7 rounded-full bg-[#06C755] text-white flex items-center justify-center font-bold text-[10px] shrink-0 shadow-sm mt-1">
              OA
            </div>

            <div className={`w-full ${bubbleWidthClass} bg-white rounded-2xl overflow-hidden shadow-md transition-all`}>
              {/* HEADER BLOCK */}
              {design.header.enabled && design.header.components.length > 0 && (
                <div
                  onClick={() => onSelectElement('header', null)}
                  style={{
                    backgroundColor: design.header.bgColor || '#FFFFFF',
                    padding: design.header.paddingAll || '16px'
                  }}
                  className={`transition-all cursor-pointer ${
                    activeSection === 'header' && !selectedId ? 'ring-2 ring-inset ring-[#06C755]' : ''
                  }`}
                >
                  {design.header.components.map((c) => renderComponent(c, 'header'))}
                </div>
              )}

              {/* HERO BLOCK */}
              {design.hero.enabled && (
                <div
                  onClick={() => onSelectElement('hero', null)}
                  className={`relative cursor-pointer group overflow-hidden ${
                    activeSection === 'hero' ? 'ring-2 ring-inset ring-[#06C755]' : ''
                  }`}
                >
                  <img
                    src={design.hero.url}
                    alt="Hero"
                    className={`w-full ${aspectRatioMap[design.hero.aspectRatio || '20:13']} ${
                      design.hero.aspectMode === 'fit' ? 'object-contain bg-slate-100' : 'object-cover'
                    }`}
                    onError={(e) => {
                      e.target.src = 'https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?auto=format&fit=crop&w=800&q=80';
                    }}
                  />
                  <div className="absolute top-2 right-2 bg-black/50 text-white text-[9px] px-2 py-0.5 rounded opacity-0 group-hover:opacity-100 transition-opacity">
                    คลิกแก้ไขรูป Hero
                  </div>
                </div>
              )}

              {/* BODY BLOCK */}
              {design.body.enabled && design.body.components.length > 0 && (
                <div
                  onClick={() => onSelectElement('body', null)}
                  style={{
                    backgroundColor: design.body.bgColor || '#FFFFFF',
                    padding: design.body.paddingAll || '20px'
                  }}
                  className={`transition-all cursor-pointer ${
                    activeSection === 'body' && !selectedId ? 'ring-2 ring-inset ring-[#06C755]' : ''
                  }`}
                >
                  {design.body.components.map((c) => renderComponent(c, 'body'))}
                </div>
              )}

              {/* FOOTER BLOCK */}
              {design.footer.enabled && design.footer.components.length > 0 && (
                <div
                  onClick={() => onSelectElement('footer', null)}
                  style={{
                    backgroundColor: design.footer.bgColor || '#FFFFFF',
                    padding: design.footer.paddingAll || '16px'
                  }}
                  className={`transition-all cursor-pointer border-t border-slate-100 ${
                    activeSection === 'footer' && !selectedId ? 'ring-2 ring-inset ring-[#06C755]' : ''
                  }`}
                >
                  {design.footer.components.map((c) => renderComponent(c, 'footer'))}
                </div>
              )}
            </div>
          </div>
        </div>

        {/* Bottom Chat Input Bar */}
        <div className="bg-white px-3 py-2 rounded-b-[26px] flex items-center gap-2 border-t border-slate-200 shrink-0">
          <div className="w-5 h-5 rounded-full bg-slate-100 text-slate-500 flex items-center justify-center text-xs font-bold">+</div>
          <div className="flex-1 bg-slate-100 rounded-full px-3 py-1 text-[11px] text-slate-400">
            พิมพ์ข้อความ...
          </div>
          <div className="text-[#06C755] font-bold text-[11px] px-1">ส่ง</div>
        </div>
      </div>

      <p className="text-[11px] text-slate-500 mt-2.5 flex items-center gap-1.5">
        <MousePointerClick className="w-3.5 h-3.5 text-[#06C755]" />
        คลิกที่ข้อความ รูปภาพ หรือปุ่มบนหน้าจอมือถือเพื่อแก้ไขได้ทันที
      </p>
    </div>
  );
};

const App = () => {
  const [activeTab, setActiveTab] = useState('chats');
  const [isSidebarOpen, setIsSidebarOpen] = useState(false);
  const [data, setData] = useState([]);
  const [bookingData, setBookingData] = useState([]);
  const [summaryData, setSummaryData] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchQuery, setSearchQuery] = useState('');
  const [bookingSearch, setBookingSearch] = useState('');
  const [summarySearch, setSummarySearch] = useState('');
  const [selectedCustomer, setSelectedCustomer] = useState(null);
  
  // Filters for Booking Tab
  const [filterActivity, setFilterActivity] = useState('all');
  const [filterItem, setFilterItem] = useState('all');

  const [visibleRecords, setVisibleRecords] = useState({});
  const [completedRecords, setCompletedRecords] = useState({});
  const [copiedId, setCopiedId] = useState(null);
  const [copiedImageId, setCopiedImageId] = useState(null);

  // LINE Flex Message Studio States
  const [altText, setAltText] = useState('ยืนยันการจองกิจกรรมจาก V-MOVE');
  const [design, setDesign] = useState(FLEX_STUDIO_TEMPLATES.booking);
  const [activeSection, setActiveSection] = useState('body'); // 'header' | 'hero' | 'body' | 'footer'
  const [selectedId, setSelectedId] = useState('bb1');
  const [mobileFlexTab, setMobileFlexTab] = useState('editor'); // 'editor' | 'preview' | 'export'
  const [exportFormat, setExportFormat] = useState('bubble'); // 'bubble' | 'message' | 'curl' | 'nodejs'
  const [flexCodeCopied, setFlexCodeCopied] = useState(false);
  const [flexImgCopied, setFlexImgCopied] = useState(false);

  // Configuration Constants
  const CRM_SHEET_ID = '1XicHQ7p4mcYo-CJvKQFymqyXrMUOP68XaUD78PyqPe0';
  const CRM_SHEET_NAME = 'FormData';
  const STATS_SHEET_ID = '19HPPuaWXnKpUTauO1C6kD0r2z4QrlRZweFvX9lruhKI';
  const BOOKING_DATA_SHEET = 'data1';
  const SUMMARY_SHEET_NAME = 'สรุปยอดจอง';
  
  // Google Apps Script Web App URL for status updates
  const WEB_APP_URL = 'https://script.google.com/macros/s/AKfycbykPRnk68c1xVID43GU9H1imxWRR_oqvlLU3RzwMBe_ZMgKYJkvc-UltDk9pcXobuTj/exec'; 

  const formatThaiFullDate = (dateVal) => {
    if (!dateVal || dateVal === '-') return '-';
    let year, month, day;
    if (typeof dateVal === 'string' && dateVal.includes('Date')) {
      const match = dateVal.match(/\d+/g);
      if (match) {
        year = parseInt(match[0]);
        month = parseInt(match[1]);
        day = parseInt(match[2]);
      }
    } else {
      const parts = String(dateVal).split('/');
      if (parts.length === 3) {
        day = parseInt(parts[0]);
        month = parseInt(parts[1]) - 1;
        year = parseInt(parts[2]);
      }
    }
    if (!day || isNaN(day)) return dateVal;
    const thaiYear = year < 2400 ? year + 543 : year;
    const months = ["มกราคม", "กุมภาพันธ์", "มีนาคม", "เมษายน", "พฤษภาคม", "มิถุนายน", "กรกฎาคม", "สิงหาคม", "กันยายน", "ตุลาคม", "พฤศจิกายน", "ธันวาคม"];
    return `${day} ${months[month]} ${thaiYear}`;
  };

  const getActivityTheme = (activity) => {
    const text = String(activity);
    if (text.includes('ตักบาตร')) return { bg: 'bg-orange-50', text: 'text-orange-600', border: 'border-orange-200', bar: 'bg-orange-500' };
    if (text.includes('จุดประทีป')) return { bg: 'bg-amber-50', text: 'text-amber-600', border: 'border-amber-200', bar: 'bg-amber-500' };
    if (text.includes('ทอดผ้าป่า')) return { bg: 'bg-purple-50', text: 'text-purple-600', border: 'border-purple-200', bar: 'bg-purple-500' };
    if (text.includes('ปล่อยปลา')) return { bg: 'bg-blue-50', text: 'text-blue-600', border: 'border-blue-200', bar: 'bg-blue-500' };
    if (text.includes('บัส') || text.includes('รถ')) return { bg: 'bg-indigo-50', text: 'text-indigo-600', border: 'border-indigo-200', bar: 'bg-indigo-500' };
    return { bg: 'bg-slate-50', text: 'text-slate-600', border: 'border-slate-200', bar: 'bg-slate-400' };
  };

  const fetchCRMData = async () => {
    try {
      const url = `https://docs.google.com/spreadsheets/d/${CRM_SHEET_ID}/gviz/tq?tqx=out:json&sheet=${CRM_SHEET_NAME}`;
      const res = await fetch(url);
      const text = await res.text();
      const json = JSON.parse(text.substring(text.indexOf('{'), text.lastIndexOf('}') + 1));
      const rows = json.table.rows;
      const cols = json.table.cols;

      const rawItems = rows.map((row, idx) => {
        const item = { id: idx, sheetRow: idx + 2 };
        if (row.c) {
          row.c.forEach((cell, i) => {
            if (cols[i]) {
              const val = cell ? cell.v : '';
              if (i === 1) item['userId'] = val || '';      
              if (i === 2) item['displayName'] = val || '-'; 
              if (i === 4) item['inputName'] = val || '-';  
              if (i === 5) item['amount'] = val || 1;
              if (i === 6) item['activity'] = val || '-';   
              if (i === 7) item['item'] = val || '-';       
              if (i === 8) item['travelTime'] = val || '-';  
              if (i === 9) item['sentStatus'] = val || '';  
              if (i === 10) item['phone2'] = val || '-';    
              if (i === 11) item['idChatOA'] = val || '';   
            }
          });
        }
        return item;
      }).filter(item => (item.userId || item.displayName) && item.idChatOA);

      const groupedMap = new Map();
      const initialCompleted = {};
      const initialVisibility = {};

      rawItems.forEach(item => {
        const identifier = String(item.userId || item.displayName).trim();
        if (!groupedMap.has(identifier)) {
          groupedMap.set(identifier, {
            userId: identifier,
            displayName: item.displayName !== '-' ? item.displayName : (item.inputName || identifier),
            inputName: item.inputName || '-',
            allRecords: [],
            lastRowIndex: item.sheetRow 
          });
        }
        const group = groupedMap.get(identifier);
        // อัปเดตให้ lastRowIndex เก็บค่าแถวล่าสุดของลูกค้ารายนั้นเสมอ
        if (item.sheetRow > group.lastRowIndex) {
          group.lastRowIndex = item.sheetRow;
        }
        const recordId = `${identifier}-${item.sheetRow}`;
        group.allRecords.push({ ...item, recordId });
        
        if (item.sentStatus === "ส่งข้อความแล้ว") {
          initialCompleted[recordId] = true;
          initialVisibility[recordId] = false; 
        } else {
          initialVisibility[recordId] = true;
        }
      });

      // เรียงลำดับรายการย่อยของแต่ละคนให้ล่าสุดอยู่ด้านบน และเรียงรายชื่อลูกค้าให้คนที่มีข้อมูลล่าสุดอยู่ด้านบน
      const sortedCustomers = Array.from(groupedMap.values())
        .map(customer => ({
          ...customer,
          allRecords: [...customer.allRecords].sort((a, b) => b.sheetRow - a.sheetRow)
        }))
        .sort((a, b) => b.lastRowIndex - a.lastRowIndex);

      setData(sortedCustomers);
      setCompletedRecords(initialCompleted);
      setVisibleRecords(initialVisibility);
    } catch (e) { console.error("Error fetching CRM Data:", e); }
  };

  const fetchBookingData = async () => {
    try {
      const url = `https://docs.google.com/spreadsheets/d/${STATS_SHEET_ID}/gviz/tq?tqx=out:json&sheet=${BOOKING_DATA_SHEET}`;
      const res = await fetch(url);
      const text = await res.text();
      const json = JSON.parse(text.substring(text.indexOf('{'), text.lastIndexOf('}') + 1));
      const bookings = json.table.rows.map((row, idx) => {
        if (!row.c) return null;
        return {
          id: idx,
          idCode: row.c[0]?.v || '-',
          date: formatThaiFullDate(row.c[1]?.v || row.c[1]?.f || '-'),
          name: row.c[3]?.v || '-',
          activity: row.c[4]?.v || '-',
          item: row.c[6]?.v || '-',
          amount: typeof row.c[7]?.v === 'number' ? row.c[7].v : 0,
          phone: row.c[8]?.v || '-',
          departure: row.c[14]?.v || '-'
        };
      }).filter(i => i && i.name !== '-' && i.amount > 0).reverse();
      setBookingData(bookings);
    } catch (e) { console.error("Error fetching Booking Data:", e); }
  };

  const fetchSummaryStats = async () => {
    try {
      const url = `https://docs.google.com/spreadsheets/d/${STATS_SHEET_ID}/gviz/tq?tqx=out:json&sheet=${encodeURIComponent(SUMMARY_SHEET_NAME)}`;
      const res = await fetch(url);
      const text = await res.text();
      const json = JSON.parse(text.substring(text.indexOf('{'), text.lastIndexOf('}') + 1));
      
      const stats = json.table.rows.map((row, idx) => {
        if (!row.c || !row.c[1]) return null;
        return {
          key: row.c[0]?.v || '-',        // A: Key
          activity: row.c[1]?.v || '-',   // B: กิจกรรม
          item: row.c[2]?.v || '-',       // C: รายการ
          amount: Number(row.c[3]?.v || 0), // D: จำนวน
          cancel: Number(row.c[4]?.v || 0), // E: ยกเลิก
          current: Number(row.c[5]?.v || 0), // F: ยอดปัจจุบัน
          ticket: Number(row.c[6]?.v || 0)   // G: รับตั๋ว
        };
      }).filter(item => item && item.activity !== 'กิจกรรม' && item.activity !== '-');
      
      setSummaryData(stats);
    } catch (e) { console.error("Error fetching Summary Stats:", e); }
  };

  const handleRefresh = async () => {
    setLoading(true);
    await Promise.all([fetchCRMData(), fetchBookingData(), fetchSummaryStats()]);
    setLoading(false);
  };

  useEffect(() => { handleRefresh(); }, []);

  const handleCopy = async (record) => {
    let phone = String(record.phone2 || "").replace(/\D/g, '');
    if (phone && !phone.startsWith("0")) phone = "0" + phone;

    const text = `🎯ยืนยันการจอง\n🎯${record.inputName}\n🎯${record.activity} ${record.item}\n☎️เบอร์โทร ${phone}\n🔔ออกเดินทางเวลา ${record.travelTime}\n⏰กรุณามาก่อนเวลาออกเดินทางอย่างน้อย 30 นาที\n🚗จุดขึ้นรถบัส วิหารคด 1 เสาB2\n\n⭐ถ้าติดธุระ ไม่สะดวกไปร่วมกิจกรรมกรุณาแจ้ง ‼️ยกเลิก ‼️ก่อนเวลาออกเดินทางอย่างน้อย 30 นาที⭐`;

    const el = document.createElement('textarea');
    el.value = text;
    document.body.appendChild(el);
    el.select();
    try {
      document.execCommand('copy');
      setCopiedId(record.recordId);
      setCompletedRecords(prev => ({ ...prev, [record.recordId]: true }));
      setVisibleRecords(prev => ({ ...prev, [record.recordId]: false }));
      
      // Update status on Sheet
      fetch(WEB_APP_URL, {
        method: 'POST',
        mode: 'no-cors',
        body: JSON.stringify({ action: "updateSentStatus", row: record.sheetRow, record })
      });

      if (record.idChatOA) {
        window.open(`https://chat.line.biz/U3f6a1691d04356af92f44255b7747167/chat/${record.idChatOA}`, '_blank');
      }

      setTimeout(() => setCopiedId(null), 1500);
    } catch (e) {}
    document.body.removeChild(el);
  };

  // Helper function to render the exact LINE Flex Message design onto HTML5 Canvas and copy as PNG Blob
  const renderFlexDesignToImageBlob = async (targetDesign) => {
    try {
      const loadImg = (src) =>
        new Promise((resolve) => {
          if (!src) return resolve(null);
          const img = new Image();
          img.crossOrigin = 'anonymous';
          img.onload = () => resolve(img);
          img.onerror = () => resolve(null);
          img.src = src;
        });

      const aspectRatioToNum = (ratio) => {
        if (!ratio || typeof ratio !== 'string' || !ratio.includes(':')) return 20 / 13;
        const [w, h] = ratio.split(':').map(Number);
        return w && h ? w / h : 20 / 13;
      };

      const sizeToPx = (size) => {
        const map = {
          xxs: 12,
          xs: 13,
          sm: 14,
          md: 16,
          lg: 19,
          xl: 22,
          xxl: 26,
          '3xl': 30
        };
        return map[size || 'md'] || 16;
      };

      const marginToPx = (margin) => {
        const map = {
          none: 0,
          xs: 5,
          sm: 9,
          md: 14,
          lg: 18,
          xl: 24,
          xxl: 32
        };
        return map[margin || 'none'] || 0;
      };

      const paddingToPx = (pad) => {
        const parsed = parseInt(pad, 10);
        return !isNaN(parsed) ? parsed : 16;
      };

      const wrapLines = (ctx, text, maxWidth) => {
        const paragraphs = String(text || '').split('\n');
        const lines = [];
        for (const para of paragraphs) {
          if (para === '') {
            lines.push('');
            continue;
          }
          const chars = Array.from(para);
          let current = '';
          for (const ch of chars) {
            const test = current + ch;
            if (ctx.measureText(test).width > maxWidth && current.length > 0) {
              lines.push(current);
              current = ch;
            } else {
              current = test;
            }
          }
          if (current) lines.push(current);
        }
        return lines.length > 0 ? lines : [''];
      };

      const widthMap = {
        nano: 220,
        micro: 260,
        kilo: 320,
        mega: 380,
        giga: 420
      };
      const bubbleWidth = widthMap[targetDesign.bubbleSize || 'mega'] || 380;
      const scale = 2;

      const heroImg = targetDesign.hero?.enabled && targetDesign.hero?.url
        ? await loadImg(targetDesign.hero.url)
        : null;

      const sectionImages = {};
      for (const secKey of ['header', 'body', 'footer']) {
        const comps = targetDesign[secKey]?.components || [];
        for (const c of comps) {
          if (c.type === 'image' && c.url) {
            sectionImages[c.id] = await loadImg(c.url);
          }
        }
      }

      const measureCanvas = document.createElement('canvas');
      const mCtx = measureCanvas.getContext('2d');

      const measureSection = (secKey) => {
        const sec = targetDesign[secKey];
        if (!sec?.enabled || !sec.components?.length) return 0;
        const pad = paddingToPx(sec.paddingAll);
        const innerW = Math.max(40, bubbleWidth - pad * 2);
        let h = pad * 2;

        sec.components.forEach((comp, idx) => {
          const mTop = idx === 0 ? 0 : marginToPx(comp.margin);
          h += mTop;
          if (comp.type === 'text') {
            const px = sizeToPx(comp.size);
            mCtx.font = `${comp.weight === 'bold' ? '700' : '400'} ${px}px Anuphan, sans-serif`;
            const lines = wrapLines(mCtx, comp.text, innerW);
            h += lines.length * (px * 1.38);
          } else if (comp.type === 'button') {
            h += comp.height === 'sm' ? 38 : 46;
          } else if (comp.type === 'separator') {
            h += 10;
          } else if (comp.type === 'spacer') {
            const sp = { xs: 8, sm: 12, md: 16, lg: 24, xl: 32, xxl: 48 }[comp.size || 'md'] || 16;
            h += sp;
          } else if (comp.type === 'image') {
            const ratio = aspectRatioToNum(comp.aspectRatio);
            h += innerW / ratio;
          }
        });
        return h;
      };

      let totalHeight = 0;
      if (targetDesign.header?.enabled && targetDesign.header.components?.length) {
        totalHeight += measureSection('header');
      }
      if (targetDesign.hero?.enabled) {
        const ratio = aspectRatioToNum(targetDesign.hero.aspectRatio);
        totalHeight += bubbleWidth / ratio;
      }
      if (targetDesign.body?.enabled && targetDesign.body.components?.length) {
        totalHeight += measureSection('body');
      }
      if (targetDesign.footer?.enabled && targetDesign.footer.components?.length) {
        totalHeight += measureSection('footer');
      }
      if (totalHeight === 0) totalHeight = 200;

      const canvas = document.createElement('canvas');
      canvas.width = bubbleWidth * scale;
      canvas.height = Math.ceil(totalHeight) * scale;
      const ctx = canvas.getContext('2d');
      ctx.scale(scale, scale);

      ctx.save();
      ctx.beginPath();
      if (typeof ctx.roundRect === 'function') {
        ctx.roundRect(0, 0, bubbleWidth, totalHeight, 20);
      } else {
        ctx.rect(0, 0, bubbleWidth, totalHeight);
      }
      ctx.clip();

      let cursorY = 0;

      const drawSection = (secKey) => {
        const sec = targetDesign[secKey];
        if (!sec?.enabled || !sec.components?.length) return;
        const pad = paddingToPx(sec.paddingAll);
        const innerW = Math.max(40, bubbleWidth - pad * 2);
        const secH = measureSection(secKey);

        ctx.fillStyle = sec.bgColor || '#FFFFFF';
        ctx.fillRect(0, cursorY, bubbleWidth, secH);

        let y = cursorY + pad;

        sec.components.forEach((comp, idx) => {
          const mTop = idx === 0 ? 0 : marginToPx(comp.margin);
          y += mTop;

          if (comp.type === 'text') {
            const px = sizeToPx(comp.size);
            ctx.font = `${comp.weight === 'bold' ? '700' : '400'} ${px}px Anuphan, sans-serif`;
            ctx.fillStyle = comp.color || '#111827';
            const align = comp.align || 'start';
            ctx.textAlign = align === 'center' ? 'center' : align === 'end' ? 'right' : 'left';
            const xPos = align === 'center' ? pad + innerW / 2 : align === 'end' ? pad + innerW : pad;
            const lines = wrapLines(ctx, comp.text, innerW);
            const lineHeight = px * 1.38;

            lines.forEach((line, lIdx) => {
              ctx.fillText(line, xPos, y + px * 0.85 + lIdx * lineHeight);
            });
            y += lines.length * lineHeight;
          } else if (comp.type === 'button') {
            const btnH = comp.height === 'sm' ? 38 : 46;
            const style = comp.style || 'primary';
            const btnColor = comp.color || '#06C755';

            if (style === 'primary' || style === 'secondary') {
              ctx.fillStyle = btnColor;
              ctx.beginPath();
              if (typeof ctx.roundRect === 'function') {
                ctx.roundRect(pad, y, innerW, btnH, 8);
              } else {
                ctx.rect(pad, y, innerW, btnH);
              }
              ctx.fill();
              ctx.fillStyle = style === 'primary' ? '#FFFFFF' : '#1F2937';
            } else {
              ctx.fillStyle = btnColor;
            }

            ctx.font = `700 ${comp.height === 'sm' ? 12 : 14}px Anuphan, sans-serif`;
            ctx.textAlign = 'center';
            ctx.fillText(comp.label || 'ปุ่มกด', pad + innerW / 2, y + btnH / 2 + 4);
            y += btnH;
          } else if (comp.type === 'separator') {
            ctx.strokeStyle = comp.color || '#E5E7EB';
            ctx.lineWidth = 1;
            ctx.beginPath();
            ctx.moveTo(pad, y + 5);
            ctx.lineTo(pad + innerW, y + 5);
            ctx.stroke();
            y += 10;
          } else if (comp.type === 'spacer') {
            const sp = { xs: 8, sm: 12, md: 16, lg: 24, xl: 32, xxl: 48 }[comp.size || 'md'] || 16;
            y += sp;
          } else if (comp.type === 'image') {
            const ratio = aspectRatioToNum(comp.aspectRatio);
            const imgH = innerW / ratio;
            const img = sectionImages[comp.id];
            ctx.save();
            ctx.beginPath();
            if (typeof ctx.roundRect === 'function') {
              ctx.roundRect(pad, y, innerW, imgH, 8);
            } else {
              ctx.rect(pad, y, innerW, imgH);
            }
            ctx.clip();
            if (img) {
              ctx.drawImage(img, pad, y, innerW, imgH);
            } else {
              ctx.fillStyle = '#e2e8f0';
              ctx.fillRect(pad, y, innerW, imgH);
            }
            ctx.restore();
            y += imgH;
          }
        });

        cursorY += secH;
      };

      drawSection('header');

      if (targetDesign.hero?.enabled) {
        const ratio = aspectRatioToNum(targetDesign.hero.aspectRatio);
        const heroH = bubbleWidth / ratio;
        if (heroImg) {
          ctx.drawImage(heroImg, 0, cursorY, bubbleWidth, heroH);
        } else {
          ctx.fillStyle = '#e2e8f0';
          ctx.fillRect(0, cursorY, bubbleWidth, heroH);
        }
        cursorY += heroH;
      }

      drawSection('body');
      drawSection('footer');
      ctx.restore();

      return await new Promise((resolve) => canvas.toBlob(resolve, 'image/png'));
    } catch (err) {
      console.error('Error rendering flex design to image:', err);
      return null;
    }
  };

  const commitBlobToClipboard = async (blob, onSuccess) => {
    try {
      if (blob && navigator.clipboard && typeof ClipboardItem !== 'undefined') {
        await navigator.clipboard.write([new ClipboardItem({ 'image/png': blob })]);
      }
    } catch (err) {
      console.warn('Clipboard image write fallback:', err);
    }
    if (typeof onSuccess === 'function') {
      onSuccess();
    }
  };

  // Build customized design for a specific CRM record using the exact layout/styles edited in Flex Studio
  const buildRecordFlexDesign = (record) => {
    let phone = String(record.phone2 || "").replace(/\D/g, '');
    if (phone && !phone.startsWith("0")) phone = "0" + phone;

    const cloned = JSON.parse(JSON.stringify(design));
    const fullName = record.inputName || '-';
    const activity = record.activity || '-';
    const item = record.item || '-';
    const travelTime = record.travelTime || '-';
    const formattedPhone = phone || '-';

    // แทนที่ข้อมูลของลูกค้าลงในองค์ประกอบข้อความที่อยู่ในเทมเพลตปัจจุบันแบบตรงตำแหน่ง
    ['header', 'body', 'footer'].forEach((secKey) => {
      const comps = cloned[secKey]?.components;
      if (!Array.isArray(comps)) return;

      comps.forEach((comp) => {
        if (comp.type !== 'text' || typeof comp.text !== 'string') return;
        let updatedText = comp.text;

        // รองรับการแทนที่ Placeholder หรือข้อความตัวอย่างตามโครงสร้างเดิม
        if (updatedText.includes('{{name}}') || updatedText.includes('คุณสมชาย ใจดี')) {
          updatedText = updatedText
            .replace(/\{\{name\}\}/g, fullName)
            .replace(/คุณสมชาย ใจดี/g, fullName);
        }
        if (updatedText.includes('{{activity}}') || updatedText.includes('ตักบาตรพระ 10,000 รูป')) {
          updatedText = updatedText
            .replace(/\{\{activity\}\}/g, activity)
            .replace(/ตักบาตรพระ 10,000 รูป/g, activity);
        }
        if (updatedText.includes('{{item}}') || updatedText.includes('ชุดสังฆทาน')) {
          updatedText = updatedText
            .replace(/\{\{item\}\}/g, item)
            .replace(/ชุดสังฆทาน/g, item);
        }
        if (updatedText.includes('{{phone}}') || updatedText.includes('081-234-5678')) {
          updatedText = updatedText
            .replace(/\{\{phone\}\}/g, formattedPhone)
            .replace(/081-234-5678/g, formattedPhone);
        }
        if (updatedText.includes('{{time}}') || updatedText.includes('05:30 น.')) {
          updatedText = updatedText
            .replace(/\{\{time\}\}/g, travelTime)
            .replace(/05:30 น\./g, travelTime);
        }

        comp.text = updatedText;
      });
    });

    return cloned;
  };

  const handleCopyRecordAsImage = async (record) => {
    const recordDesign = buildRecordFlexDesign(record);
    const result = await renderFlexDesignToImageBlob(recordDesign);
    await commitBlobToClipboard(result, () => {
      setCopiedImageId(record.recordId);
      setCompletedRecords(prev => ({ ...prev, [record.recordId]: true }));
      setVisibleRecords(prev => ({ ...prev, [record.recordId]: false }));

      fetch(WEB_APP_URL, {
        method: 'POST',
        mode: 'no-cors',
        body: JSON.stringify({ action: "updateSentStatus", row: record.sheetRow, record })
      });

      if (record.idChatOA) {
        window.open(`https://chat.line.biz/U3f6a1691d04356af92f44255b7747167/chat/${record.idChatOA}`, '_blank');
      }

      setTimeout(() => setCopiedImageId(null), 1800);
    });
  };

  // Flex Studio Handlers
  const applyTemplate = (key) => {
    const tpl = JSON.parse(JSON.stringify(FLEX_STUDIO_TEMPLATES[key]));
    setDesign(tpl);
    setActiveSection('body');
    setSelectedId(tpl.body.components[0]?.id || null);
  };

  const handleSelectElement = (section, compId) => {
    setActiveSection(section);
    setSelectedId(compId);
    setMobileFlexTab('editor');
  };

  const toggleSection = (sectionKey) => {
    setDesign((prev) => ({
      ...prev,
      [sectionKey]: {
        ...prev[sectionKey],
        enabled: !prev[sectionKey].enabled
      }
    }));
  };

  const updateSectionProp = (sectionKey, prop, value) => {
    setDesign((prev) => ({
      ...prev,
      [sectionKey]: {
        ...prev[sectionKey],
        [prop]: value
      }
    }));
  };

  const addComponent = (type) => {
    if (activeSection === 'hero') return;
    const newId = `${activeSection[0]}_${Date.now()}`;
    let newComp = { id: newId, type, margin: 'md' };

    if (type === 'text') {
      newComp = { ...newComp, text: 'ข้อความใหม่ของคุณ', size: 'md', color: '#111827', weight: 'regular', align: 'start', wrap: true };
    } else if (type === 'button') {
      newComp = { ...newComp, label: 'คลิกที่นี่', style: 'primary', color: '#06C755', height: 'md', actionType: 'uri', actionValue: 'https://line.me' };
    } else if (type === 'separator') {
      newComp = { ...newComp, color: '#E5E7EB' };
    } else if (type === 'spacer') {
      newComp = { ...newComp, size: 'md' };
    } else if (type === 'image') {
      newComp = { ...newComp, url: 'https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?auto=format&fit=crop&w=800&q=80', aspectRatio: '16:9', aspectMode: 'cover' };
    }

    setDesign((prev) => ({
      ...prev,
      [activeSection]: {
        ...prev[activeSection],
        enabled: true,
        components: [...prev[activeSection].components, newComp]
      }
    }));
    setSelectedId(newId);
  };

  const updateComponent = (sectionKey, compId, prop, value) => {
    setDesign((prev) => ({
      ...prev,
      [sectionKey]: {
        ...prev[sectionKey],
        components: prev[sectionKey].components.map((c) =>
          c.id === compId ? { ...c, [prop]: value } : c
        )
      }
    }));
  };

  const moveComponent = (sectionKey, index, direction) => {
    const list = [...design[sectionKey].components];
    const targetIdx = index + direction;
    if (targetIdx < 0 || targetIdx >= list.length) return;
    const [removed] = list.splice(index, 1);
    list.splice(targetIdx, 0, removed);
    setDesign((prev) => ({
      ...prev,
      [sectionKey]: { ...prev[sectionKey], components: list }
    }));
  };

  const deleteComponent = (sectionKey, compId) => {
    setDesign((prev) => ({
      ...prev,
      [sectionKey]: {
        ...prev[sectionKey],
        components: prev[sectionKey].components.filter((c) => c.id !== compId)
      }
    }));
    if (selectedId === compId) setSelectedId(null);
  };

  const selectedComponent = useMemo(() => {
    if (!selectedId || activeSection === 'hero') return null;
    return design[activeSection]?.components.find((c) => c.id === selectedId) || null;
  }, [design, activeSection, selectedId]);

  const generatedFlexCode = useMemo(() => {
    const bubbleObj = generateFlexBubbleJSON(design);
    const fullFlexMessage = {
      type: 'flex',
      altText: altText || 'LINE Flex Message',
      contents: bubbleObj
    };

    if (exportFormat === 'bubble') {
      return JSON.stringify(bubbleObj, null, 2);
    }
    if (exportFormat === 'message') {
      return JSON.stringify(fullFlexMessage, null, 2);
    }
    if (exportFormat === 'curl') {
      const payload = JSON.stringify({
        to: 'USER_ID_HERE',
        messages: [fullFlexMessage]
      }, null, 2);
      return `curl -v -X POST https://api.line.me/v2/bot/message/push \\\n-H 'Content-Type: application/json' \\\n-H 'Authorization: Bearer {YOUR_CHANNEL_ACCESS_TOKEN}' \\\n-d '${payload}'`;
    }
    if (exportFormat === 'nodejs') {
      return `// ติดตั้ง SDK: npm install @line/bot-sdk\nconst line = require('@line/bot-sdk');\n\nconst client = new line.messagingApi.MessagingApiClient({\n  channelAccessToken: 'YOUR_CHANNEL_ACCESS_TOKEN',\n});\n\nasync function sendFlexMessage(userId) {\n  await client.pushMessage({\n    to: userId,\n    messages: [\n      ${JSON.stringify(fullFlexMessage, null, 6).replace(/\n/g, '\n      ')}\n    ],\n  });\n}`;
    }
    return '';
  }, [design, altText, exportFormat]);

  const handleCopyFlexStudioCode = () => {
    const el = document.createElement('textarea');
    el.value = generatedFlexCode;
    document.body.appendChild(el);
    el.select();
    document.execCommand('copy');
    document.body.removeChild(el);
    setFlexCodeCopied(true);
    setTimeout(() => setFlexCodeCopied(false), 2000);
  };

  const handleDownloadFlexJSON = () => {
    const blob = new Blob([generatedFlexCode], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `line-flex-message-${Date.now()}.json`;
    a.click();
    URL.revokeObjectURL(url);
  };

  const handleCopyStudioDesignAsImage = async () => {
    const result = await renderFlexDesignToImageBlob(design);
    await commitBlobToClipboard(result, () => {
      setFlexImgCopied(true);
      setTimeout(() => setFlexImgCopied(false), 2000);
    });
  };

  const filteredStats = useMemo(() => {
    return summaryData.filter(s => 
      String(s.activity).toLowerCase().includes(summarySearch.toLowerCase()) || 
      String(s.item).toLowerCase().includes(summarySearch.toLowerCase()) ||
      String(s.key).toLowerCase().includes(summarySearch.toLowerCase())
    );
  }, [summaryData, summarySearch]);

  const filteredBooking = useMemo(() => {
    return bookingData.filter(b => {
      const matchSearch = String(b.name).toLowerCase().includes(bookingSearch.toLowerCase());
      const matchAct = filterActivity === 'all' || b.activity === filterActivity;
      const matchItem = filterItem === 'all' || b.item === filterItem;
      return matchSearch && matchAct && matchItem;
    });
  }, [bookingData, bookingSearch, filterActivity, filterItem]);

  // จัดเรียงรายชื่อลูกค้า: คนที่ยังส่งไม่ครบอยู่ด้านบน (เรียงตามล่าสุด) และคนที่ส่งครบทุกรายการแล้วอยู่ด้านล่างอัตโนมัติ
  const sortedCustomers = useMemo(() => {
    return data
      .filter(c => c.displayName.toLowerCase().includes(searchQuery.toLowerCase()))
      .sort((a, b) => {
        const aDone = a.allRecords.every(r => completedRecords[r.recordId]);
        const bDone = b.allRecords.every(r => completedRecords[r.recordId]);
        if (aDone !== bDone) {
          return aDone ? 1 : -1;
        }
        return b.lastRowIndex - a.lastRowIndex;
      });
  }, [data, searchQuery, completedRecords]);

  return (
    <div className="h-screen bg-[#f0f4f8] flex flex-col md:flex-row font-sans text-slate-700 overflow-hidden text-[13px]">
      
      {/* SIDEBAR NAVIGATION */}
      <aside className={`fixed inset-0 z-50 md:relative md:translate-x-0 transition-transform w-64 bg-slate-900 text-slate-400 flex flex-col ${isSidebarOpen ? 'translate-x-0' : '-translate-x-full'}`}>
        <div className="p-5 flex items-center justify-between border-b border-white/5">
          <div className="flex items-center space-x-2">
            <Zap size={18} className="text-blue-500" fill="currentColor" />
            <span className="font-black text-white italic tracking-tighter text-lg">V-MOVE CRM</span>
          </div>
          <button onClick={() => setIsSidebarOpen(false)} className="md:hidden text-slate-400"><X size={20} /></button>
        </div>
        
        <nav className="p-3 space-y-1 flex-1 overflow-y-auto">
          {[
            { id: 'chats', label: 'หน้าแชท lineOA', icon: MessageSquare },
            { id: 'booking', label: 'รายการกิจกรรม', icon: ClipboardList },
            { id: 'summary', label: 'สถิติรายการ', icon: BarChart3 },
            { id: 'flex', label: 'LINE Flex Message', icon: Palette }
          ].map(menu => (
            <button 
              key={menu.id}
              onClick={() => { setActiveTab(menu.id); setIsSidebarOpen(false); }}
              className={`w-full flex items-center space-x-3 px-4 py-2.5 rounded-xl transition-all ${activeTab === menu.id ? 'bg-blue-600 text-white shadow-lg shadow-blue-900/20' : 'hover:bg-white/5 hover:text-white'}`}
            >
              <menu.icon size={18} />
              <span className="font-semibold">{menu.label}</span>
            </button>
          ))}
        </nav>
      </aside>

      {/* MAIN CONTENT AREA */}
      <main className="flex-1 flex flex-col min-w-0 bg-[#f4f7fa] shadow-2xl relative z-10 overflow-hidden">
        <header className="h-16 border-b border-slate-200/80 bg-[#f8fafc] flex items-center justify-between px-6 shrink-0">
          <div className="flex items-center space-x-4">
            <button onClick={() => setIsSidebarOpen(true)} className="md:hidden p-2 bg-slate-200/50 rounded-lg"><Menu size={18} /></button>
            <h2 className="text-[16px] font-black text-slate-800 tracking-tight flex items-center gap-2">
               {activeTab === 'chats' ? 'จัดการส่งข้อความยืนยัน' : activeTab === 'booking' ? 'ตรวจสอบรายชื่อจอง' : activeTab === 'summary' ? 'สรุปยอดจองรายกิจกรรม' : (
                 <>
                   <span>LINE Flex Studio</span>
                   <span className="text-[10px] font-bold bg-emerald-100 text-[#06C755] px-2 py-0.5 rounded-full">No-Code Builder</span>
                 </>
               )}
            </h2>
          </div>

          {activeTab === 'flex' ? (
            <div className="flex items-center gap-2 overflow-x-auto max-w-[60vw]">
              <span className="text-[11px] font-medium text-slate-400 hidden xl:inline">เทมเพลตเริ่มต้น:</span>
              {Object.entries(FLEX_STUDIO_TEMPLATES).map(([key, tpl]) => {
                const Icon = tpl.icon;
                return (
                  <button
                    key={key}
                    onClick={() => applyTemplate(key)}
                    className="flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-[11px] font-bold bg-slate-200/60 hover:bg-emerald-50 hover:text-[#06C755] text-slate-700 transition-colors whitespace-nowrap border border-transparent hover:border-emerald-200"
                  >
                    <Icon className="w-3.5 h-3.5" />
                    {tpl.name}
                  </button>
                );
              })}
            </div>
          ) : (
            <button onClick={handleRefresh} className="p-2.5 hover:bg-slate-200/60 rounded-full transition-colors text-slate-500 hover:text-blue-600">
              <RefreshCw size={18} className={loading ? 'animate-spin' : ''} />
            </button>
          )}
        </header>

        <div className="flex-1 overflow-hidden flex flex-col">
          
          {/* TAB: LINE FLEX MESSAGE STUDIO */}
          {activeTab === 'flex' && (
            <div className="flex-1 flex flex-col overflow-hidden">
              {/* Mobile Tabs Switcher */}
              <div className="lg:hidden bg-white border-b border-slate-200 grid grid-cols-3 p-1.5 gap-1 shrink-0">
                <button
                  onClick={() => setMobileFlexTab('editor')}
                  className={`py-2 rounded-lg text-xs font-semibold flex items-center justify-center gap-1.5 ${
                    mobileFlexTab === 'editor' ? 'bg-[#06C755] text-white' : 'text-slate-600'
                  }`}
                >
                  <Settings2 className="w-4 h-4" /> ออกแบบ
                </button>
                <button
                  onClick={() => setMobileFlexTab('preview')}
                  className={`py-2 rounded-lg text-xs font-semibold flex items-center justify-center gap-1.5 ${
                    mobileFlexTab === 'preview' ? 'bg-[#06C755] text-white' : 'text-slate-600'
                  }`}
                >
                  <Smartphone className="w-4 h-4" /> ตัวอย่าง
                </button>
                <button
                  onClick={() => setMobileFlexTab('export')}
                  className={`py-2 rounded-lg text-xs font-semibold flex items-center justify-center gap-1.5 ${
                    mobileFlexTab === 'export' ? 'bg-[#06C755] text-white' : 'text-slate-600'
                  }`}
                >
                  <Code2 className="w-4 h-4" /> Export โค้ด
                </button>
              </div>

              {/* 3-Column Workspace */}
              <div className="flex-1 grid grid-cols-1 lg:grid-cols-12 overflow-hidden">
                {/* COLUMN 1: VISUAL BUILDER & INSPECTOR (LEFT) */}
                <div className={`lg:col-span-5 xl:col-span-4 bg-white border-r border-slate-200 overflow-y-auto h-full p-4 space-y-5 custom-scrollbar ${
                  mobileFlexTab === 'editor' ? 'block' : 'hidden lg:block'
                }`}>
                  {/* Global Card Settings */}
                  <div className="bg-slate-50 rounded-xl p-3.5 border border-slate-200/80 space-y-3">
                    <div className="flex items-center justify-between">
                      <span className="text-xs font-bold uppercase tracking-wider text-slate-500 flex items-center gap-1.5">
                        <LayoutTemplate className="w-3.5 h-3.5 text-[#06C755]" /> ตั้งค่าการ์ดหลัก (Bubble)
                      </span>
                      <select
                        value={design.bubbleSize}
                        onChange={(e) => setDesign({ ...design, bubbleSize: e.target.value })}
                        className="text-xs bg-white border border-slate-300 rounded-md px-2 py-1 font-medium focus:outline-none focus:border-[#06C755]"
                      >
                        <option value="nano">ขนาด Nano (เล็กจิ๋ว)</option>
                        <option value="micro">ขนาด Micro (เล็ก)</option>
                        <option value="kilo">ขนาด Kilo (กลาง)</option>
                        <option value="mega">ขนาด Mega (มาตรฐานแนะนำ)</option>
                        <option value="giga">ขนาด Giga (ใหญ่พิเศษ)</option>
                      </select>
                    </div>
                    <div>
                      <label className="block text-xs font-medium text-slate-600 mb-1">
                        ข้อความแจ้งเตือนบนหน้าจอล็อก (altText)
                      </label>
                      <input
                        type="text"
                        value={altText}
                        onChange={(e) => setAltText(e.target.value)}
                        placeholder="เช่น คุณได้รับคูปองส่วนลดพิเศษ..."
                        className="w-full text-xs bg-white border border-slate-300 rounded-lg px-3 py-2 focus:outline-none focus:border-[#06C755]"
                      />
                    </div>
                  </div>

                  {/* Section Tabs (Header / Hero / Body / Footer) */}
                  <div>
                    <div className="text-xs font-bold uppercase tracking-wider text-slate-500 mb-2 flex items-center gap-1.5">
                      <Layers className="w-3.5 h-3.5 text-[#06C755]" /> 1. เลือกส่วนประกอบของ Flex (Blocks)
                    </div>
                    <div className="grid grid-cols-4 gap-1.5 bg-slate-100 p-1 rounded-xl">
                      {[
                        { key: 'header', label: 'Header' },
                        { key: 'hero', label: 'Hero รูปหลัก' },
                        { key: 'body', label: 'Body เนื้อหา' },
                        { key: 'footer', label: 'Footer ปุ่ม' }
                      ].map((sec) => {
                        const isEnabled = design[sec.key].enabled;
                        const isActive = activeSection === sec.key;
                        return (
                          <button
                            key={sec.key}
                            onClick={() => {
                              setActiveSection(sec.key);
                              setSelectedId(design[sec.key].components?.[0]?.id || null);
                            }}
                            className={`py-2 px-1 rounded-lg text-xs font-semibold transition-all flex flex-col items-center gap-1 ${
                              isActive
                                ? 'bg-white text-[#06C755] shadow-sm'
                                : 'text-slate-600 hover:text-slate-900'
                            }`}
                          >
                            <span>{sec.label}</span>
                            <span className={`w-1.5 h-1.5 rounded-full ${isEnabled ? 'bg-[#06C755]' : 'bg-slate-300'}`} />
                          </button>
                        );
                      })}
                    </div>
                  </div>

                  {/* Active Section Configuration */}
                  <div className="border border-slate-200 rounded-xl p-4 space-y-4 bg-white shadow-sm">
                    <div className="flex items-center justify-between border-b border-slate-100 pb-3">
                      <div>
                        <h2 className="font-bold text-sm text-slate-800 capitalize">
                          ส่วน {activeSection.toUpperCase()}
                        </h2>
                        <p className="text-[11px] text-slate-500">
                          {activeSection === 'hero' ? 'รูปภาพแบนเนอร์ขนาดเต็มความกว้างการ์ด' : 'จัดการองค์ประกอบภายในกล่องนี้'}
                        </p>
                      </div>
                      <label className="inline-flex items-center gap-2 cursor-pointer">
                        <input
                          type="checkbox"
                          checked={design[activeSection].enabled}
                          onChange={() => toggleSection(activeSection)}
                          className="sr-only peer"
                        />
                        <div className="w-9 h-5 bg-slate-200 peer-focus:outline-none rounded-full peer peer-checked:after:translate-x-full peer-checked:after:border-white after:content-[''] after:absolute after:top-[2px] after:left-[2px] after:bg-white after:border-slate-300 after:border after:rounded-full after:h-4 after:w-4 after:transition-all peer-checked:bg-[#06C755] relative"></div>
                        <span className="text-xs font-medium text-slate-600">
                          {design[activeSection].enabled ? 'เปิดใช้งาน' : 'ซ่อน'}
                        </span>
                      </label>
                    </div>

                    {design[activeSection].enabled && (
                      <>
                        {activeSection === 'hero' ? (
                          <div className="space-y-3">
                            <div>
                              <label className="block text-xs font-medium text-slate-700 mb-1">ลิงก์รูปภาพ (Image URL ต้องเป็น HTTPS)</label>
                              <input
                                type="text"
                                value={design.hero.url}
                                onChange={(e) => updateSectionProp('hero', 'url', e.target.value)}
                                placeholder="https://example.com/image.jpg"
                                className="w-full text-xs border border-slate-300 rounded-lg px-3 py-2 focus:outline-none focus:border-[#06C755]"
                              />
                            </div>
                            <div className="grid grid-cols-2 gap-3">
                              <div>
                                <label className="block text-xs font-medium text-slate-700 mb-1">สัดส่วนภาพ (Aspect Ratio)</label>
                                <select
                                  value={design.hero.aspectRatio}
                                  onChange={(e) => updateSectionProp('hero', 'aspectRatio', e.target.value)}
                                  className="w-full text-xs border border-slate-300 rounded-lg px-2.5 py-2"
                                >
                                  <option value="20:13">20:13 (มาตรฐานแบนเนอร์)</option>
                                  <option value="16:9">16:9 (จอกว้าง)</option>
                                  <option value="1:1">1:1 (สี่เหลี่ยมจัตุรัส)</option>
                                  <option value="4:3">4:3 (รูปถ่ายทั่วไป)</option>
                                  <option value="3:1">3:1 (แถบยาว)</option>
                                </select>
                              </div>
                              <div>
                                <label className="block text-xs font-medium text-slate-700 mb-1">การแสดงผลภาพ</label>
                                <select
                                  value={design.hero.aspectMode}
                                  onChange={(e) => updateSectionProp('hero', 'aspectMode', e.target.value)}
                                  className="w-full text-xs border border-slate-300 rounded-lg px-2.5 py-2"
                                >
                                  <option value="cover">Cover (เต็มกรอบ)</option>
                                  <option value="fit">Fit (เห็นครบทั้งภาพ)</option>
                                </select>
                              </div>
                            </div>
                          </div>
                        ) : (
                          <div className="space-y-4">
                            <div className="grid grid-cols-2 gap-3 bg-slate-50 p-2.5 rounded-lg">
                              <div>
                                <label className="block text-[11px] font-medium text-slate-600 mb-1">สีพื้นหลังกล่อง</label>
                                <div className="flex items-center gap-1.5">
                                  <input
                                    type="color"
                                    value={design[activeSection].bgColor || '#FFFFFF'}
                                    onChange={(e) => updateSectionProp(activeSection, 'bgColor', e.target.value)}
                                    className="w-7 h-7 rounded cursor-pointer border-0"
                                  />
                                  <input
                                    type="text"
                                    value={design[activeSection].bgColor || '#FFFFFF'}
                                    onChange={(e) => updateSectionProp(activeSection, 'bgColor', e.target.value)}
                                    className="w-full text-xs border border-slate-300 rounded px-2 py-1 uppercase font-mono"
                                  />
                                </div>
                              </div>
                              <div>
                                <label className="block text-[11px] font-medium text-slate-600 mb-1">ระยะขอบด้านใน (Padding)</label>
                                <select
                                  value={design[activeSection].paddingAll || '16px'}
                                  onChange={(e) => updateSectionProp(activeSection, 'paddingAll', e.target.value)}
                                  className="w-full text-xs border border-slate-300 rounded px-2 py-1.5 bg-white"
                                >
                                  <option value="8px">แคบ (8px)</option>
                                  <option value="12px">เล็ก (12px)</option>
                                  <option value="16px">ปกติ (16px)</option>
                                  <option value="20px">กว้าง (20px)</option>
                                  <option value="24px">กว้างมาก (24px)</option>
                                </select>
                              </div>
                            </div>

                            <div>
                              <span className="block text-[11px] font-semibold text-slate-500 mb-1.5">+ เพิ่มองค์ประกอบใหม่:</span>
                              <div className="flex flex-wrap gap-1.5">
                                <button
                                  onClick={() => addComponent('text')}
                                  className="flex items-center gap-1 px-2.5 py-1.5 bg-emerald-50 hover:bg-emerald-100 text-[#06C755] rounded-lg text-xs font-semibold transition-colors"
                                >
                                  <Type className="w-3.5 h-3.5" /> ข้อความ
                                </button>
                                <button
                                  onClick={() => addComponent('button')}
                                  className="flex items-center gap-1 px-2.5 py-1.5 bg-blue-50 hover:bg-blue-100 text-blue-600 rounded-lg text-xs font-semibold transition-colors"
                                >
                                  <Square className="w-3.5 h-3.5" /> ปุ่มกด
                                </button>
                                <button
                                  onClick={() => addComponent('image')}
                                  className="flex items-center gap-1 px-2.5 py-1.5 bg-purple-50 hover:bg-purple-100 text-purple-600 rounded-lg text-xs font-semibold transition-colors"
                                >
                                  <ImageIcon className="w-3.5 h-3.5" /> รูปภาพ
                                </button>
                                <button
                                  onClick={() => addComponent('separator')}
                                  className="flex items-center gap-1 px-2.5 py-1.5 bg-slate-100 hover:bg-slate-200 text-slate-700 rounded-lg text-xs font-semibold transition-colors"
                                >
                                  <Minus className="w-3.5 h-3.5" /> เส้นคั่น
                                </button>
                              </div>
                            </div>

                            <div className="space-y-1.5">
                              <span className="block text-[11px] font-semibold text-slate-500">รายการในส่วนนี้ ({design[activeSection].components.length}):</span>
                              {design[activeSection].components.length === 0 ? (
                                <div className="text-center py-4 text-xs text-slate-400 border border-dashed border-slate-200 rounded-lg">
                                  ยังไม่มีองค์ประกอบ กดปุ่มด้านบนเพื่อเพิ่มได้เลย
                                </div>
                              ) : (
                                <div className="space-y-1.5">
                                  {design[activeSection].components.map((comp, idx) => {
                                    const isSelected = selectedId === comp.id;
                                    return (
                                      <div
                                        key={comp.id}
                                        onClick={() => setSelectedId(comp.id)}
                                        className={`flex items-center justify-between p-2 rounded-lg border text-xs cursor-pointer transition-all ${
                                          isSelected
                                            ? 'border-[#06C755] bg-emerald-50/50 font-semibold text-slate-900'
                                            : 'border-slate-200 hover:border-slate-300 text-slate-600'
                                        }`}
                                      >
                                        <div className="flex items-center gap-2 truncate pr-2">
                                          <span className="px-1.5 py-0.5 rounded bg-slate-200/70 text-[10px] uppercase font-mono text-slate-700">
                                            {comp.type}
                                          </span>
                                          <span className="truncate">
                                            {comp.type === 'text' ? comp.text : comp.type === 'button' ? comp.label : comp.type === 'image' ? 'รูปภาพแทรก' : 'เส้นคั่น'}
                                          </span>
                                        </div>
                                        <div className="flex items-center gap-0.5 shrink-0" onClick={(e) => e.stopPropagation()}>
                                          <button
                                            onClick={() => moveComponent(activeSection, idx, -1)}
                                            disabled={idx === 0}
                                            className="p-1 hover:bg-slate-200 rounded disabled:opacity-30"
                                            title="เลื่อนขึ้น"
                                          >
                                            <ArrowUp className="w-3.5 h-3.5" />
                                          </button>
                                          <button
                                            onClick={() => moveComponent(activeSection, idx, 1)}
                                            disabled={idx === design[activeSection].components.length - 1}
                                            className="p-1 hover:bg-slate-200 rounded disabled:opacity-30"
                                            title="เลื่อนลง"
                                          >
                                            <ArrowDown className="w-3.5 h-3.5" />
                                          </button>
                                          <button
                                            onClick={() => deleteComponent(activeSection, comp.id)}
                                            className="p-1 hover:bg-red-100 text-red-500 rounded ml-1"
                                            title="ลบ"
                                          >
                                            <Trash2 className="w-3.5 h-3.5" />
                                          </button>
                                        </div>
                                      </div>
                                    );
                                  })}
                                </div>
                              )}
                            </div>
                          </div>
                        )}
                      </>
                    )}
                  </div>

                  {/* Selected Element Property Inspector */}
                  {selectedComponent && design[activeSection].enabled && activeSection !== 'hero' && (
                    <div className="border-2 border-[#06C755]/30 bg-emerald-50/20 rounded-xl p-4 space-y-3.5">
                      <div className="flex items-center justify-between">
                        <span className="text-xs font-bold text-[#06C755] uppercase tracking-wider flex items-center gap-1.5">
                          <Settings2 className="w-3.5 h-3.5" /> ปรับแต่งรายละเอียด ({selectedComponent.type})
                        </span>
                      </div>

                      {selectedComponent.type === 'text' && (
                        <div className="space-y-3">
                          <div>
                            <label className="block text-xs font-medium text-slate-700 mb-1">ข้อความ</label>
                            <textarea
                              rows={2}
                              value={selectedComponent.text}
                              onChange={(e) => updateComponent(activeSection, selectedComponent.id, 'text', e.target.value)}
                              className="w-full text-xs border border-slate-300 rounded-lg p-2 focus:outline-none focus:border-[#06C755] bg-white"
                            />
                          </div>
                          <div className="grid grid-cols-2 gap-2.5">
                            <div>
                              <label className="block text-xs font-medium text-slate-700 mb-1">ขนาดตัวอักษร</label>
                              <select
                                value={selectedComponent.size}
                                onChange={(e) => updateComponent(activeSection, selectedComponent.id, 'size', e.target.value)}
                                className="w-full text-xs border border-slate-300 rounded-lg px-2 py-1.5 bg-white"
                              >
                                <option value="xxs">XXS (เล็กจิ๋ว)</option>
                                <option value="xs">XS (เล็กมาก)</option>
                                <option value="sm">SM (เล็ก)</option>
                                <option value="md">MD (ปกติ)</option>
                                <option value="lg">LG (ใหญ่)</option>
                                <option value="xl">XL (หัวข้อ)</option>
                                <option value="xxl">XXL (หัวข้อใหญ่)</option>
                                <option value="3xl">3XL (ใหญ่พิเศษ)</option>
                              </select>
                            </div>
                            <div>
                              <label className="block text-xs font-medium text-slate-700 mb-1">สีข้อความ</label>
                              <div className="flex items-center gap-1.5">
                                <input
                                  type="color"
                                  value={selectedComponent.color || '#111827'}
                                  onChange={(e) => updateComponent(activeSection, selectedComponent.id, 'color', e.target.value)}
                                  className="w-7 h-7 rounded cursor-pointer"
                                />
                                <input
                                  type="text"
                                  value={selectedComponent.color || '#111827'}
                                  onChange={(e) => updateComponent(activeSection, selectedComponent.id, 'color', e.target.value)}
                                  className="w-full text-xs border border-slate-300 rounded px-2 py-1 bg-white font-mono"
                                />
                              </div>
                            </div>
                          </div>
                          <div className="grid grid-cols-2 gap-2.5">
                            <div>
                              <label className="block text-xs font-medium text-slate-700 mb-1">ความหนา & จัดแนว</label>
                              <div className="flex items-center gap-1">
                                <button
                                  onClick={() => updateComponent(activeSection, selectedComponent.id, 'weight', selectedComponent.weight === 'bold' ? 'regular' : 'bold')}
                                  className={`px-2.5 py-1.5 rounded border text-xs font-bold ${
                                    selectedComponent.weight === 'bold' ? 'bg-slate-800 text-white border-slate-800' : 'bg-white text-slate-700 border-slate-300'
                                  }`}
                                >
                                  B
                                </button>
                                {['start', 'center', 'end'].map((al) => (
                                  <button
                                    key={al}
                                    onClick={() => updateComponent(activeSection, selectedComponent.id, 'align', al)}
                                    className={`p-1.5 rounded border ${
                                      selectedComponent.align === al ? 'bg-slate-800 text-white border-slate-800' : 'bg-white text-slate-700 border-slate-300'
                                    }`}
                                  >
                                    {al === 'start' ? <AlignLeft className="w-3.5 h-3.5" /> : al === 'center' ? <AlignCenter className="w-3.5 h-3.5" /> : <AlignRight className="w-3.5 h-3.5" />}
                                  </button>
                                ))}
                              </div>
                            </div>
                            <div>
                              <label className="block text-xs font-medium text-slate-700 mb-1">ระยะห่างด้านบน (Margin)</label>
                              <select
                                value={selectedComponent.margin || 'none'}
                                onChange={(e) => updateComponent(activeSection, selectedComponent.id, 'margin', e.target.value)}
                                className="w-full text-xs border border-slate-300 rounded-lg px-2 py-1.5 bg-white"
                              >
                                <option value="none">ชิด (None)</option>
                                <option value="xs">XS</option>
                                <option value="sm">SM</option>
                                <option value="md">MD</option>
                                <option value="lg">LG</option>
                                <option value="xl">XL</option>
                              </select>
                            </div>
                          </div>
                        </div>
                      )}

                      {selectedComponent.type === 'button' && (
                        <div className="space-y-3">
                          <div>
                            <label className="block text-xs font-medium text-slate-700 mb-1">ข้อความบนปุ่ม</label>
                            <input
                              type="text"
                              value={selectedComponent.label}
                              onChange={(e) => updateComponent(activeSection, selectedComponent.id, 'label', e.target.value)}
                              className="w-full text-xs border border-slate-300 rounded-lg px-3 py-2 bg-white"
                            />
                          </div>
                          <div className="grid grid-cols-2 gap-2.5">
                            <div>
                              <label className="block text-xs font-medium text-slate-700 mb-1">สไตล์ปุ่ม</label>
                              <select
                                value={selectedComponent.style}
                                onChange={(e) => updateComponent(activeSection, selectedComponent.id, 'style', e.target.value)}
                                className="w-full text-xs border border-slate-300 rounded-lg px-2 py-1.5 bg-white"
                              >
                                <option value="primary">Primary (ทึบ ตัวอักษรขาว)</option>
                                <option value="secondary">Secondary (สีอ่อน ตัวอักษรเข้ม)</option>
                                <option value="link">Link (ไม่มีพื้นหลัง)</option>
                              </select>
                            </div>
                            <div>
                              <label className="block text-xs font-medium text-slate-700 mb-1">สีปุ่ม</label>
                              <div className="flex items-center gap-1.5">
                                <input
                                  type="color"
                                  value={selectedComponent.color || '#06C755'}
                                  onChange={(e) => updateComponent(activeSection, selectedComponent.id, 'color', e.target.value)}
                                  className="w-7 h-7 rounded cursor-pointer"
                                />
                                <input
                                  type="text"
                                  value={selectedComponent.color || '#06C755'}
                                  onChange={(e) => updateComponent(activeSection, selectedComponent.id, 'color', e.target.value)}
                                  className="w-full text-xs border border-slate-300 rounded px-2 py-1 bg-white font-mono"
                                />
                              </div>
                            </div>
                          </div>
                          <div className="grid grid-cols-2 gap-2.5">
                            <div>
                              <label className="block text-xs font-medium text-slate-700 mb-1">การทำงานเมื่อกด (Action)</label>
                              <select
                                value={selectedComponent.actionType}
                                onChange={(e) => updateComponent(activeSection, selectedComponent.id, 'actionType', e.target.value)}
                                className="w-full text-xs border border-slate-300 rounded-lg px-2 py-1.5 bg-white"
                              >
                                <option value="uri">เปิดลิงก์เว็บไซต์ (URI)</option>
                                <option value="message">ส่งข้อความเข้าแชท (Message)</option>
                                <option value="postback">ส่งค่า Postback Data</option>
                              </select>
                            </div>
                            <div>
                              <label className="block text-xs font-medium text-slate-700 mb-1">ความสูง & ระยะห่าง</label>
                              <div className="flex gap-1">
                                <select
                                  value={selectedComponent.height || 'md'}
                                  onChange={(e) => updateComponent(activeSection, selectedComponent.id, 'height', e.target.value)}
                                  className="w-1/2 text-xs border border-slate-300 rounded-lg px-1.5 py-1.5 bg-white"
                                >
                                  <option value="sm">เตี้ย (SM)</option>
                                  <option value="md">ปกติ (MD)</option>
                                </select>
                                <select
                                  value={selectedComponent.margin || 'none'}
                                  onChange={(e) => updateComponent(activeSection, selectedComponent.id, 'margin', e.target.value)}
                                  className="w-1/2 text-xs border border-slate-300 rounded-lg px-1.5 py-1.5 bg-white"
                                >
                                  <option value="none">ชิดบน</option>
                                  <option value="xs">ห่าง XS</option>
                                  <option value="sm">ห่าง SM</option>
                                  <option value="md">ห่าง MD</option>
                                </select>
                              </div>
                            </div>
                          </div>
                          <div>
                            <label className="block text-xs font-medium text-slate-700 mb-1">
                              {selectedComponent.actionType === 'uri' ? 'URL ปลายทาง (https://...)' : selectedComponent.actionType === 'message' ? 'ข้อความที่จะส่งอัตโนมัติ' : 'Postback Data'}
                            </label>
                            <input
                              type="text"
                              value={selectedComponent.actionValue}
                              onChange={(e) => updateComponent(activeSection, selectedComponent.id, 'actionValue', e.target.value)}
                              className="w-full text-xs border border-slate-300 rounded-lg px-3 py-2 bg-white font-mono"
                            />
                          </div>
                        </div>
                      )}

                      {selectedComponent.type === 'image' && (
                        <div className="space-y-3">
                          <div>
                            <label className="block text-xs font-medium text-slate-700 mb-1">URL รูปภาพ (HTTPS)</label>
                            <input
                              type="text"
                              value={selectedComponent.url}
                              onChange={(e) => updateComponent(activeSection, selectedComponent.id, 'url', e.target.value)}
                              className="w-full text-xs border border-slate-300 rounded-lg px-3 py-2 bg-white"
                            />
                          </div>
                          <div className="grid grid-cols-2 gap-2.5">
                            <div>
                              <label className="block text-xs font-medium text-slate-700 mb-1">สัดส่วน</label>
                              <select
                                value={selectedComponent.aspectRatio}
                                onChange={(e) => updateComponent(activeSection, selectedComponent.id, 'aspectRatio', e.target.value)}
                                className="w-full text-xs border border-slate-300 rounded-lg px-2 py-1.5 bg-white"
                              >
                                <option value="16:9">16:9</option>
                                <option value="20:13">20:13</option>
                                <option value="1:1">1:1</option>
                                <option value="4:3">4:3</option>
                              </select>
                            </div>
                            <div>
                              <label className="block text-xs font-medium text-slate-700 mb-1">ระยะห่างด้านบน</label>
                              <select
                                value={selectedComponent.margin || 'md'}
                                onChange={(e) => updateComponent(activeSection, selectedComponent.id, 'margin', e.target.value)}
                                className="w-full text-xs border border-slate-300 rounded-lg px-2 py-1.5 bg-white"
                              >
                                <option value="none">None</option>
                                <option value="sm">SM</option>
                                <option value="md">MD</option>
                                <option value="lg">LG</option>
                              </select>
                            </div>
                          </div>
                        </div>
                      )}

                      {selectedComponent.type === 'separator' && (
                        <div className="grid grid-cols-2 gap-2.5">
                          <div>
                            <label className="block text-xs font-medium text-slate-700 mb-1">สีเส้นคั่น</label>
                            <input
                              type="color"
                              value={selectedComponent.color || '#E5E7EB'}
                              onChange={(e) => updateComponent(activeSection, selectedComponent.id, 'color', e.target.value)}
                              className="w-full h-8 rounded cursor-pointer"
                            />
                          </div>
                          <div>
                            <label className="block text-xs font-medium text-slate-700 mb-1">ระยะห่างด้านบน</label>
                            <select
                              value={selectedComponent.margin || 'md'}
                              onChange={(e) => updateComponent(activeSection, selectedComponent.id, 'margin', e.target.value)}
                              className="w-full text-xs border border-slate-300 rounded-lg px-2 py-1.5 bg-white"
                            >
                              <option value="sm">SM</option>
                              <option value="md">MD</option>
                              <option value="lg">LG</option>
                              <option value="xl">XL</option>
                            </select>
                          </div>
                        </div>
                      )}
                    </div>
                  )}
                </div>

                {/* COLUMN 2: REAL-TIME LINE CHAT PREVIEW (CENTER) */}
                <div className={`lg:col-span-4 xl:col-span-4 bg-slate-100/80 border-r border-slate-200 overflow-y-auto h-full flex flex-col items-center justify-center custom-scrollbar ${
                  mobileFlexTab === 'preview' ? 'block' : 'hidden lg:flex'
                }`}>
                  <LinePreviewRenderer
                    design={design}
                    altText={altText}
                    onSelectElement={handleSelectElement}
                    selectedId={selectedId}
                    activeSection={activeSection}
                  />
                </div>

                {/* COLUMN 3: EXPORT CODE & INTEGRATION (RIGHT) */}
                <div className={`lg:col-span-3 xl:col-span-4 bg-slate-900 text-slate-100 overflow-y-auto h-full flex flex-col ${
                  mobileFlexTab === 'export' ? 'block' : 'hidden lg:flex'
                }`}>
                  {/* Export Header */}
                  <div className="p-4 border-b border-slate-800 space-y-3 shrink-0">
                    <div className="flex flex-wrap items-center justify-between gap-2">
                      <span className="text-xs font-bold uppercase tracking-wider text-emerald-400 flex items-center gap-1.5">
                        <Code2 className="w-4 h-4" /> Export Code & Image
                      </span>
                      <div className="flex items-center gap-1.5">
                        <button
                          onClick={handleCopyStudioDesignAsImage}
                          className={`flex items-center gap-1 px-2.5 py-1.5 rounded-lg text-[11px] font-semibold transition-all ${
                            flexImgCopied
                              ? 'bg-emerald-500 text-white'
                              : 'bg-indigo-600 hover:bg-indigo-500 text-white'
                          }`}
                          title="คัดลอกเป็นการ์ดรูปภาพเพื่อวางในแชท LINE OA"
                        >
                          {flexImgCopied ? <Check className="w-3.5 h-3.5" /> : <ImageIcon className="w-3.5 h-3.5" />}
                          {flexImgCopied ? 'คัดลอกรูปแล้ว!' : 'รูปภาพ'}
                        </button>
                        <button
                          onClick={handleDownloadFlexJSON}
                          className="p-1.5 rounded-lg bg-slate-800 hover:bg-slate-700 text-slate-300 transition-colors"
                          title="ดาวน์โหลดไฟล์ .json"
                        >
                          <Download className="w-4 h-4" />
                        </button>
                        <button
                          onClick={handleCopyFlexStudioCode}
                          className={`flex items-center gap-1.5 px-3 py-1.5 rounded-lg text-[11px] font-semibold transition-all ${
                            flexCodeCopied
                              ? 'bg-emerald-500 text-white'
                              : 'bg-[#06C755] hover:bg-emerald-500 text-white'
                          }`}
                        >
                          {flexCodeCopied ? <Check className="w-3.5 h-3.5" /> : <Copy className="w-3.5 h-3.5" />}
                          {flexCodeCopied ? 'คัดลอกแล้ว!' : 'คัดลอกโค้ด'}
                        </button>
                      </div>
                    </div>

                    {/* Format Switcher */}
                    <div className="grid grid-cols-2 sm:grid-cols-4 gap-1 bg-slate-950 p-1 rounded-lg">
                      {[
                        { id: 'bubble', label: 'Bubble JSON' },
                        { id: 'message', label: 'Flex Object' },
                        { id: 'curl', label: 'cURL API' },
                        { id: 'nodejs', label: 'Node.js' }
                      ].map((fmt) => (
                        <button
                          key={fmt.id}
                          onClick={() => setExportFormat(fmt.id)}
                          className={`py-1.5 px-2 rounded text-[11px] font-semibold transition-colors ${
                            exportFormat === fmt.id
                              ? 'bg-slate-800 text-[#06C755]'
                              : 'text-slate-400 hover:text-slate-200'
                          }`}
                        >
                          {fmt.label}
                        </button>
                      ))}
                    </div>

                    {/* Helper Tip */}
                    <p className="text-[11px] text-slate-400 leading-relaxed">
                      {exportFormat === 'bubble' && '💡 เหมาะสำหรับนำไปวางใน LINE Flex Message Simulator หรือใส่ใน Carousel'}
                      {exportFormat === 'message' && '💡 โครงสร้าง Message Object สมบูรณ์ พร้อมใส่ใน Array messages[] ของ Messaging API'}
                      {exportFormat === 'curl' && '💡 คำสั่งทดสอบยิง Push Message ผ่าน Terminal ได้ทันที (เปลี่ยน Token และ User ID)'}
                      {exportFormat === 'nodejs' && '💡 โค้ดพร้อมใช้งานสำหรับ @line/bot-sdk v9+'}
                    </p>
                  </div>

                  {/* Code Viewer */}
                  <div className="flex-1 p-4 overflow-auto font-mono text-xs leading-relaxed text-emerald-300/90 selection:bg-emerald-500/30 custom-scrollbar">
                    <pre className="whitespace-pre-wrap break-all">{generatedFlexCode}</pre>
                  </div>
                </div>
              </div>
            </div>
          )}

          {/* TAB: SUMMARY STATS (NEWLY ADDED) */}
          {activeTab === 'summary' && (
            <div className="p-6 h-full flex flex-col space-y-4">
              <div className="flex flex-col md:flex-row gap-4">
                 <div className="relative flex-1">
                   <Search className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={16} />
                   <input 
                    type="text" 
                    placeholder="ค้นหา Key, กิจกรรม หรือรายการ..." 
                    className="w-full pl-12 pr-4 py-3 bg-[#f8fafc] border border-slate-200/80 rounded-2xl text-[14px] focus:ring-2 focus:ring-blue-500/20 outline-none shadow-sm" 
                    value={summarySearch} 
                    onChange={(e) => setSummarySearch(e.target.value)} 
                   />
                 </div>
                 <div className="flex items-center bg-blue-50/90 px-5 py-2 rounded-2xl border border-blue-200/60 shrink-0">
                    <TrendingUp size={18} className="text-blue-600 mr-3" />
                    <div>
                      <p className="text-[9px] font-bold text-blue-500 uppercase tracking-tighter">ยอดจองรวม</p>
                      <p className="text-[15px] font-black text-blue-700">{summaryData.reduce((acc, c) => acc + c.current, 0).toLocaleString()} ท่าน</p>
                    </div>
                 </div>
              </div>

              <div className="flex-1 overflow-y-auto pr-2 space-y-3 custom-scrollbar">
                {filteredStats.length > 0 ? filteredStats.map((item, idx) => {
                  const theme = getActivityTheme(item.activity);
                  const percent = item.amount > 0 ? Math.min(100, (item.current / item.amount) * 100) : 0;
                  
                  return (
                    <div key={idx} className="group bg-[#f8fafc] border border-slate-200/80 rounded-2xl p-4 hover:shadow-lg hover:bg-white transition-all border-l-4" style={{ borderLeftColor: `var(--tw-text-opacity, 1) ${theme.text}` }}>
                      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
                        <div className="flex items-start space-x-4">
                          <div className={`w-12 h-12 rounded-xl flex flex-col items-center justify-center shrink-0 ${theme.bg} ${theme.text} border ${theme.border}`}>
                            <Hash size={10} className="opacity-50" />
                            <span className="font-black text-[14px] leading-tight tracking-tighter">{item.key}</span>
                          </div>
                          <div>
                            <div className="flex items-center space-x-2 mb-1">
                              <span className={`px-2 py-0.5 rounded-lg text-[10px] font-black uppercase tracking-wider ${theme.bg} ${theme.text} border ${theme.border}`}>
                                {item.activity}
                              </span>
                            </div>
                            <h4 className="font-bold text-slate-800 text-[15px] line-clamp-1">{item.item}</h4>
                          </div>
                        </div>

                        <div className="grid grid-cols-4 md:flex items-center gap-2 md:gap-8">
                           <div className="text-center md:w-16">
                              <p className="text-[9px] font-bold text-slate-400 uppercase tracking-tighter">เป้าหมาย</p>
                              <p className="text-[15px] font-black text-slate-400 tabular-nums">{item.amount}</p>
                           </div>
                           <div className="text-center md:w-16">
                              <p className="text-[9px] font-bold text-blue-400 uppercase tracking-tighter">จอง</p>
                              <p className="text-[17px] font-black text-blue-600 tabular-nums">{item.current}</p>
                           </div>
                           <div className="text-center md:w-16">
                              <p className="text-[9px] font-bold text-rose-400 uppercase tracking-tighter">ยกเลิก</p>
                              <p className="text-[15px] font-black text-rose-500 tabular-nums">{item.cancel}</p>
                           </div>
                           <div className="text-center md:w-16">
                              <p className="text-[9px] font-bold text-emerald-400 uppercase tracking-tighter">รับตั๋ว</p>
                              <p className="text-[15px] font-black text-emerald-600 tabular-nums">{item.ticket}</p>
                           </div>
                        </div>
                      </div>

                      <div className="mt-4 flex items-center space-x-3">
                        <div className="flex-1 bg-slate-200/80 h-2 rounded-full overflow-hidden">
                          <div 
                            className={`h-full ${theme.bar} transition-all duration-1000`} 
                            style={{ width: `${percent}%` }}
                          ></div>
                        </div>
                        <span className="text-[10px] font-black text-slate-400 w-8 text-right">{Math.round(percent)}%</span>
                      </div>
                    </div>
                  );
                }) : (
                  <div className="h-40 flex flex-col items-center justify-center text-slate-400">
                    <Activity size={32} className="mb-2 opacity-30" />
                    <p className="font-bold italic">ไม่พบข้อมูลสถิติที่ตรงกับเงื่อนไข</p>
                  </div>
                )}
              </div>
            </div>
          )}

          {/* TAB: BOOKING LIST */}
          {activeTab === 'booking' && (
            <div className="p-6 h-full flex flex-col space-y-4">
              <div className="flex flex-wrap gap-3 p-4 bg-[#f8fafc] rounded-2xl border border-slate-200/80 shadow-sm">
                <div className="relative flex-1 min-w-[200px]">
                  <Search size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" />
                  <input type="text" placeholder="ค้นหาชื่อผู้จอง..." className="w-full pl-10 pr-4 py-2 bg-[#f1f5f9] rounded-xl text-[13px] border border-slate-200 outline-none focus:bg-white focus:ring-2 focus:ring-blue-500/20" value={bookingSearch} onChange={(e) => setBookingSearch(e.target.value)} />
                </div>
                <select className="px-3 py-2 bg-[#f1f5f9] border border-slate-200 rounded-xl text-[12px] font-bold outline-none cursor-pointer" value={filterActivity} onChange={(e) => setFilterActivity(e.target.value)}>
                   <option value="all">กิจกรรมทั้งหมด</option>
                   {[...new Set(bookingData.map(b => b.activity))].map(a => <option key={a} value={a}>{a}</option>)}
                </select>
                <select className="px-3 py-2 bg-[#f1f5f9] border border-slate-200 rounded-xl text-[12px] font-bold outline-none cursor-pointer" value={filterItem} onChange={(e) => setFilterItem(e.target.value)}>
                   <option value="all">รายการทั้งหมด</option>
                   {[...new Set(bookingData.map(b => b.item))].map(i => <option key={i} value={i}>{i}</option>)}
                </select>
              </div>

              <div className="flex-1 overflow-auto border border-slate-200/80 rounded-2xl bg-[#f8fafc] shadow-sm">
                <table className="w-full text-left border-collapse min-w-[800px]">
                  <thead className="sticky top-0 bg-[#eef2f6] text-[10px] font-black uppercase tracking-widest text-slate-500 border-b border-slate-200">
                    <tr>
                      <th className="px-6 py-4">วันที่</th>
                      <th className="px-6 py-4">ชื่อผู้จอง</th>
                      <th className="px-6 py-4">กิจกรรม / รายการ</th>
                      <th className="px-6 py-4 text-center">จำนวน</th>
                      <th className="px-6 py-4 text-right">รถออก</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-200/60">
                    {filteredBooking.map((item, idx) => {
                      const theme = getActivityTheme(item.activity);
                      return (
                        <tr key={idx} className="hover:bg-white/80 transition-colors group">
                          <td className="px-6 py-4 text-slate-500 font-medium">{item.date}</td>
                          <td className={`px-6 py-4 font-bold ${theme.text}`}>{item.name}</td>
                          <td className="px-6 py-4">
                            <div className="flex flex-col">
                              <span className="text-[10px] font-bold text-slate-400 uppercase">{item.activity}</span>
                              <span className="font-semibold text-slate-700">{item.item}</span>
                            </div>
                          </td>
                          <td className="px-6 py-4 text-center">
                             <span className="px-3 py-1 bg-slate-200/70 rounded-lg font-black text-slate-700 tabular-nums">{item.amount}</span>
                          </td>
                          <td className="px-6 py-4 text-right">
                             <span className="font-black text-rose-500 tabular-nums">{item.departure}</span>
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {/* TAB: CHATS / CRM */}
          {activeTab === 'chats' && (
            <div className="flex h-full">
              {/* Customer List Sidebar */}
              <div className="w-80 border-r border-slate-200/80 bg-[#edf2f7] flex flex-col shrink-0">
                <div className="p-4 border-b border-slate-200/80 bg-[#f8fafc]">
                  <div className="relative">
                    <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" size={14} />
                    <input 
                      type="text" 
                      placeholder="ค้นหาชื่อลูกค้า..." 
                      className="w-full pl-9 pr-3 py-2 bg-[#eef2f6] rounded-xl text-[12px] outline-none border border-slate-200/60 focus:bg-white focus:ring-2 focus:ring-blue-500/10" 
                      value={searchQuery} 
                      onChange={(e) => setSearchQuery(e.target.value)} 
                    />
                  </div>
                </div>

                <div className="flex-1 overflow-y-auto p-3 space-y-2 custom-scrollbar">
                   {sortedCustomers.map(customer => {
                      const isDone = customer.allRecords.every(r => completedRecords[r.recordId]);
                      const isActive = selectedCustomer?.userId === customer.userId;
                      return (
                        <button 
                          key={customer.userId}
                          onClick={() => setSelectedCustomer(customer)}
                          className={`w-full text-left p-3 rounded-2xl border transition-all relative group ${isActive ? 'bg-white border-blue-300 shadow-md' : isDone ? 'bg-emerald-50/70 border-emerald-200/70' : 'bg-[#f8fafc] border-slate-200/80 hover:bg-white hover:border-slate-300'}`}
                        >
                           <div className="flex items-center justify-between mb-1">
                              <span className={`text-[13px] font-bold truncate ${isActive ? 'text-blue-600' : 'text-slate-800'}`}>{customer.displayName}</span>
                              <span className={`text-[10px] font-black px-1.5 py-0.5 rounded-md ${isDone ? 'bg-emerald-500 text-white' : 'bg-slate-200 text-slate-600'}`}>
                                {customer.allRecords.filter(r => completedRecords[r.recordId]).length}/{customer.allRecords.length}
                              </span>
                           </div>
                           <p className="text-[11px] text-slate-500 truncate italic">ล่าสุด: {customer.allRecords[0]?.activity}</p>
                           {isActive && <div className="absolute right-3 top-1/2 -translate-y-1/2 text-blue-500"><ChevronRight size={16} /></div>}
                        </button>
                      );
                   })}
                </div>
              </div>

              {/* Chat Detail / Actions */}
              <div className="flex-1 overflow-hidden flex flex-col bg-[#f4f7fa]">
                 {selectedCustomer ? (
                   <>
                    <div className="p-6 bg-[#f8fafc] border-b border-slate-200/80 flex items-center justify-between shadow-sm">
                       <div className="flex items-center space-x-4">
                          <div className="w-12 h-12 bg-gradient-to-br from-blue-500 to-indigo-600 rounded-2xl flex items-center justify-center text-white text-lg font-black shadow-lg shadow-blue-500/20">
                             {selectedCustomer.displayName[0]}
                          </div>
                          <div>
                             <h3 className="text-lg font-black text-slate-800 tracking-tight leading-none">{selectedCustomer.displayName}</h3>
                          </div>
                       </div>
                       {selectedCustomer.allRecords[0]?.idChatOA && (
                         <a href={`https://chat.line.biz/U3f6a1691d04356af92f44255b7747167/chat/${selectedCustomer.allRecords[0].idChatOA}`} target="_blank" className="flex items-center space-x-2 px-4 py-2 bg-emerald-50 text-emerald-600 border border-emerald-200/80 rounded-xl font-black text-[11px] hover:bg-emerald-600 hover:text-white transition-all shadow-sm">
                           <ExternalLink size={14} /> <span>เปิด LINE OA CHAT</span>
                         </a>
                       )}
                    </div>

                    <div className="flex-1 overflow-y-auto p-6 space-y-4 custom-scrollbar">
                      {selectedCustomer.allRecords.map((record) => {
                        const theme = getActivityTheme(record.activity);
                        const isSent = completedRecords[record.recordId];
                        const isVisible = visibleRecords[record.recordId] !== false;

                        return (
                          <div key={record.recordId} className={`group bg-[#f8fafc] rounded-2xl border-2 transition-all ${isSent ? 'border-emerald-500/80 shadow-sm opacity-85' : 'border-slate-200/90 hover:bg-white shadow-sm'}`}>
                             <div className="p-4 flex flex-col md:flex-row gap-4 items-center">
                                <button onClick={() => setVisibleRecords(v => ({...v, [record.recordId]: !isVisible}))} className={`p-2 rounded-xl transition-colors ${isVisible ? 'text-blue-600 bg-blue-100/70' : 'text-slate-400 bg-slate-200/70'}`}>
                                   {isVisible ? <Eye size={18} /> : <EyeOff size={18} />}
                                </button>
                                
                                <div className={`flex-1 grid grid-cols-2 md:grid-cols-5 gap-4 transition-all ${!isVisible ? 'opacity-25 grayscale pointer-events-none' : ''}`}>
                                   <div className="col-span-2 md:col-span-1">
                                      <p className="text-[9px] font-black text-slate-400 uppercase mb-1">ชื่อ-นามสกุล</p>
                                      <span className="font-bold text-slate-800 text-[12px] block truncate" title={record.inputName}>{record.inputName}</span>
                                   </div>
                                   <div className="col-span-1">
                                      <p className="text-[9px] font-black text-slate-400 uppercase mb-1">กิจกรรม</p>
                                      <span className={`px-2 py-1 rounded-lg font-bold text-[11px] inline-block ${theme.bg} ${theme.text} border ${theme.border}`}>{record.activity}</span>
                                   </div>
                                   <div className="col-span-1">
                                      <p className="text-[9px] font-black text-slate-400 uppercase mb-1">รายการ</p>
                                      <span className="font-bold text-slate-800 text-[12px]">{record.item}</span>
                                   </div>
                                   <div className="col-span-1">
                                      <p className="text-[9px] font-black text-slate-400 uppercase mb-1">เบอร์โทร</p>
                                      <span className="font-bold text-slate-600 text-[12px] tabular-nums">{record.phone2}</span>
                                   </div>
                                   <div className="col-span-1">
                                      <p className="text-[9px] font-black text-slate-400 uppercase mb-1">เวลาออกรถ</p>
                                      <span className="font-black text-rose-500 text-[13px]">{record.travelTime}</span>
                                   </div>
                                </div>

                                <div className="shrink-0 flex flex-col sm:flex-row gap-2">
                                   {isSent && !isVisible ? (
                                     <div className="w-40 py-3 flex flex-col items-center justify-center text-emerald-600 bg-emerald-50/90 rounded-xl border border-emerald-200/80">
                                        <CheckCircle2 size={20} />
                                        <span className="text-[10px] font-black mt-1 uppercase tracking-widest">ส่งแล้ว</span>
                                     </div>
                                   ) : (
                                     <>
                                       <button 
                                        onClick={() => handleCopy(record)}
                                        className={`px-3.5 py-3 rounded-xl flex items-center justify-center space-x-1.5 font-black text-[11px] uppercase tracking-wider transition-all shadow-md active:scale-95 ${copiedId === record.recordId ? 'bg-emerald-500 text-white' : 'bg-blue-600 text-white hover:bg-blue-700 shadow-blue-500/20'}`}
                                        title="คัดลอกเป็นข้อความ"
                                       >
                                          {copiedId === record.recordId ? <Check size={15} /> : <Copy size={14} />}
                                          <span>ข้อความ</span>
                                       </button>

                                       <button 
                                        onClick={() => handleCopyRecordAsImage(record)}
                                        className={`px-3.5 py-3 rounded-xl flex items-center justify-center space-x-1.5 font-black text-[11px] uppercase tracking-wider transition-all shadow-md active:scale-95 ${copiedImageId === record.recordId ? 'bg-emerald-500 text-white' : 'bg-indigo-600 text-white hover:bg-indigo-700 shadow-indigo-500/20'}`}
                                        title="คัดลอกเป็นการ์ดรูปภาพ Flex"
                                       >
                                          {copiedImageId === record.recordId ? <Check size={15} /> : <ImageIcon size={14} />}
                                          <span>รูปการ์ด</span>
                                       </button>
                                     </>
                                   )}
                                </div>
                             </div>
                          </div>
                        )
                      })}
                    </div>
                   </>
                 ) : (
                   <div className="flex-1 flex flex-col items-center justify-center text-slate-400 opacity-70 p-12 text-center">
                      <div className="w-24 h-24 bg-slate-200/60 rounded-full flex items-center justify-center mb-6">
                         <MessageSquare size={48} className="text-slate-400" />
                      </div>
                      <h3 className="text-xl font-black italic tracking-tighter text-slate-500 uppercase">V-MOVE DASHBOARD</h3>
                      <p className="font-bold tracking-widest text-[10px] uppercase mt-2">โปรดเลือกรายชื่อในแถบด้านข้างเพื่อจัดการข้อมูล</p>
                   </div>
                 )}
              </div>
            </div>
          )}

        </div>
      </main>

      <style dangerouslySetInnerHTML={{ __html: `
        @import url('https://fonts.googleapis.com/css2?family=Anuphan:wght@300;400;500;600;700;800;900&display=swap');
        * { font-family: 'Anuphan', sans-serif; }
        .custom-scrollbar::-webkit-scrollbar { width: 5px; height: 5px; }
        .custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
        .custom-scrollbar::-webkit-scrollbar-thumb { background: #e2e8f0; border-radius: 10px; }
        .custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #cbd5e1; }
      `}} />
    </div>
  );
};

export default App;