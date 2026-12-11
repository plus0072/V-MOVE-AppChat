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
            { id: 'summary', label: 'สถิติรายการ', icon: BarChart3 }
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
               {activeTab === 'chats' ? 'จัดการส่งข้อความยืนยัน' : activeTab === 'booking' ? 'ตรวจสอบรายชื่อจอง' : 'สรุปยอดจองรายกิจกรรม'}
            </h2>
          </div>

          <button onClick={handleRefresh} className="p-2.5 hover:bg-slate-200/60 rounded-full transition-colors text-slate-500 hover:text-blue-600">
            <RefreshCw size={18} className={loading ? 'animate-spin' : ''} />
          </button>
        </header>

        <div className="flex-1 overflow-hidden flex flex-col">
          
          {/* TAB: SUMMARY STATS */}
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
                      {[...selectedCustomer.allRecords]
                        .sort((a, b) => {
                          const aSent = Boolean(completedRecords[a.recordId]);
                          const bSent = Boolean(completedRecords[b.recordId]);
                          if (aSent !== bSent) {
                            return aSent ? 1 : -1;
                          }
                          return b.sheetRow - a.sheetRow;
                        })
                        .map((record) => {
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
                                     <button 
                                      onClick={() => handleCopy(record)}
                                      className={`w-40 py-3 rounded-xl flex items-center justify-center space-x-2 font-black text-[11px] uppercase tracking-wider transition-all shadow-md active:scale-95 ${copiedId === record.recordId ? 'bg-emerald-500 text-white' : 'bg-blue-600 text-white hover:bg-blue-700 shadow-blue-500/20'}`}
                                      title="คัดลอกเป็นข้อความ"
                                     >
                                        {copiedId === record.recordId ? <Check size={16} /> : <Copy size={14} />}
                                        <span>คัดลอก & ส่งแชท</span>
                                     </button>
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