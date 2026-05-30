package com.studentnotes.editor;

public class EditorTemplate {

    public static String build(String mediaBaseUrl) {
        StringBuilder sb = new StringBuilder();

        sb.append("<!DOCTYPE html><html><head><meta charset=\"UTF-8\"/>\n");
        sb.append("<style>\n");

        // Reset
        sb.append("*{margin:0;padding:0;box-sizing:border-box;}\n");
        sb.append("html,body{height:100%;background:#c8c8c8;font-family:'Segoe UI',Arial,sans-serif;}\n");

        // Layout: sidebar + main
        sb.append("#layout{display:flex;height:100vh;}\n");

        // Page sidebar
        sb.append("#sidebar{\n");
        sb.append("  width:110px;min-width:110px;background:#3a3a3a;\n");
        sb.append("  overflow-y:auto;padding:10px 6px;\n");
        sb.append("  display:flex;flex-direction:column;gap:8px;\n");
        sb.append("  align-items:center;\n");
        sb.append("}\n");
        sb.append(".page-thumb{\n");
        sb.append("  width:88px;height:124px;background:white;\n");
        sb.append("  border:2px solid #666;border-radius:2px;\n");
        sb.append("  cursor:pointer;position:relative;\n");
        sb.append("  display:flex;flex-direction:column;\n");
        sb.append("  overflow:hidden;flex-shrink:0;\n");
        sb.append("}\n");
        sb.append(".page-thumb.active{border:2px solid #3498db;}\n");
        sb.append(".page-thumb .pnum{\n");
        sb.append("  position:absolute;bottom:2px;right:4px;\n");
        sb.append("  font-size:9px;color:#999;\n");
        sb.append("}\n");
        sb.append("#add-page-btn{\n");
        sb.append("  width:88px;height:32px;background:#555;\n");
        sb.append("  border:2px dashed #888;border-radius:4px;\n");
        sb.append("  color:#bbb;font-size:20px;cursor:pointer;\n");
        sb.append("  display:flex;align-items:center;justify-content:center;\n");
        sb.append("  flex-shrink:0;\n");
        sb.append("}\n");
        sb.append("#add-page-btn:hover{background:#666;}\n");

        // Main scroll area
        sb.append("#main{\n");
        sb.append("  flex:1;overflow-y:auto;overflow-x:auto;\n");
        sb.append("  padding:20px 30px;background:#c8c8c8;\n");
        sb.append("}\n");

        // Pages container
        sb.append("#pages{display:flex;flex-direction:column;gap:24px;align-items:center;}\n");

        // A4 page
        sb.append(".page{\n");
        sb.append("  background:white;width:794px;min-height:1123px;\n");
        sb.append("  position:relative;\n");
        sb.append("  box-shadow:0 4px 18px rgba(0,0,0,0.25);\n");
        sb.append("  flex-shrink:0;\n");
        sb.append("}\n");

        // Editable area inside page
        sb.append(".page-editor{\n");
        sb.append("  padding:60px 72px;\n");
        sb.append("  min-height:1000px;\n");
        sb.append("  outline:none;\n");
        sb.append("  font-size:14px;\n");
        sb.append("  line-height:1.8;\n");
        sb.append("  color:#222;\n");
        sb.append("  position:relative;z-index:1;\n");
        sb.append("}\n");
        sb.append(".page-editor:empty:before{\n");
        sb.append("  content:'Click here and start typing...';\n");
        sb.append("  color:#bbb;pointer-events:none;\n");
        sb.append("}\n");
        sb.append(".page-editor img{max-width:100%;display:block;margin:4px 0;}\n");

        // Floating elements
        sb.append(".fel{\n");
        sb.append("  position:absolute;cursor:move;z-index:10;\n");
        sb.append("  user-select:none;\n");
        sb.append("}\n");
        sb.append(".fel img,.fel video{width:100%;height:100%;display:block;pointer-events:none;}\n");
        sb.append(".fel.sel{outline:2px solid #2980b9;}\n");

        // Text box
        sb.append(".tbox{border:2px solid #3498db;background:rgba(255,255,255,0.97);padding:6px;}\n");
        sb.append(".tbox-inner{outline:none;cursor:text;font-size:14px;min-height:20px;pointer-events:all;}\n");

        // Link box — CLEAN: only show label, no path shown
        sb.append(".lbox{\n");
        sb.append("  border:2px solid #2471a3;border-radius:5px;\n");
        sb.append("  background:#ddeeff;padding:8px 14px;\n");
        sb.append("  display:inline-block;\n");
        sb.append("}\n");
        sb.append(".lbox-label{\n");
        sb.append("  font-weight:bold;color:#1a5276;font-size:13px;\n");
        sb.append("  text-decoration:underline;outline:none;\n");
        sb.append("  cursor:text;pointer-events:all;\n");
        sb.append("  white-space:nowrap;\n");
        sb.append("}\n");

        // Resize handles — only visible when selected
        sb.append(".rh{\n");
        sb.append("  position:absolute;width:11px;height:11px;\n");
        sb.append("  background:#2980b9;border:2px solid white;\n");
        sb.append("  border-radius:2px;z-index:30;display:none;\n");
        sb.append("}\n");
        sb.append(".sel .rh{display:block;}\n");
        sb.append(".rh.nw{top:-6px;left:-6px;cursor:nw-resize;}\n");
        sb.append(".rh.n{top:-6px;left:calc(50% - 5px);cursor:n-resize;}\n");
        sb.append(".rh.ne{top:-6px;right:-6px;cursor:ne-resize;}\n");
        sb.append(".rh.e{top:calc(50% - 5px);right:-6px;cursor:e-resize;}\n");
        sb.append(".rh.se{bottom:-6px;right:-6px;cursor:se-resize;}\n");
        sb.append(".rh.s{bottom:-6px;left:calc(50% - 5px);cursor:s-resize;}\n");
        sb.append(".rh.sw{bottom:-6px;left:-6px;cursor:sw-resize;}\n");
        sb.append(".rh.w{top:calc(50% - 5px);left:-6px;cursor:w-resize;}\n");

        // Rotate handle
        sb.append(".rrot{\n");
        sb.append("  position:absolute;width:14px;height:14px;\n");
        sb.append("  background:#e74c3c;border:2px solid white;\n");
        sb.append("  border-radius:50%;top:-32px;left:calc(50% - 7px);\n");
        sb.append("  cursor:crosshair;z-index:30;display:none;\n");
        sb.append("}\n");
        sb.append(".rrot::after{content:'';position:absolute;width:2px;height:20px;background:#e74c3c;left:4px;top:12px;}\n");
        sb.append(".sel .rrot{display:block;}\n");

        // Context menu
        sb.append("#ctx{\n");
        sb.append("  position:fixed;background:white;border:1px solid #ccc;\n");
        sb.append("  border-radius:4px;box-shadow:0 4px 16px rgba(0,0,0,0.15);\n");
        sb.append("  z-index:9999;display:none;min-width:150px;\n");
        sb.append("  padding:4px 0;font-size:13px;\n");
        sb.append("}\n");
        sb.append(".ctx-item{\n");
        sb.append("  padding:7px 16px;cursor:pointer;color:#222;\n");
        sb.append("  display:flex;align-items:center;gap:8px;\n");
        sb.append("}\n");
        sb.append(".ctx-item:hover{background:#eaf4fb;}\n");
        sb.append(".ctx-sep{height:1px;background:#eee;margin:3px 0;}\n");

        // Badge
        sb.append("#badge{\n");
        sb.append("  position:fixed;bottom:16px;right:16px;\n");
        sb.append("  background:#27ae60;color:white;\n");
        sb.append("  padding:6px 16px;border-radius:20px;\n");
        sb.append("  font-size:12px;font-weight:bold;\n");
        sb.append("  opacity:0;transition:opacity 0.4s;\n");
        sb.append("  pointer-events:none;z-index:9998;\n");
        sb.append("}\n");
        sb.append("#badge.show{opacity:1;}\n");

        sb.append("</style></head><body>\n");

        // Context menu HTML
        sb.append("<div id=\"ctx\">\n");
        sb.append("  <div class=\"ctx-item\" onclick=\"doCut()\">Cut</div>\n");
        sb.append("  <div class=\"ctx-item\" onclick=\"doCopy()\">Copy</div>\n");
        sb.append("  <div class=\"ctx-item\" onclick=\"doPaste()\">Paste</div>\n");
        sb.append("  <div class=\"ctx-sep\"></div>\n");
        sb.append("  <div class=\"ctx-item\" onclick=\"deleteSelected()\">Delete</div>\n");
        sb.append("  <div class=\"ctx-sep\" id=\"ctx-link-sep\" style=\"display:none\"></div>\n");
        sb.append("  <div class=\"ctx-item\" id=\"ctx-edit-link\" style=\"display:none\" onclick=\"editLinkLabel()\">Rename Link</div>\n");
        sb.append("</div>\n");

        sb.append("<div id=\"layout\">\n");

        // Sidebar
        sb.append("  <div id=\"sidebar\">\n");
        sb.append("    <div id=\"page-thumbs\"></div>\n");
        sb.append("    <div id=\"add-page-btn\" onclick=\"addPage()\" title=\"Add new page\">+</div>\n");
        sb.append("  </div>\n");

        // Main
        sb.append("  <div id=\"main\">\n");
        sb.append("    <div id=\"pages\"></div>\n");
        sb.append("  </div>\n");
        sb.append("</div>\n");
        sb.append("<div id=\"badge\">Done!</div>\n");

        sb.append("<script>\n");
        sb.append("var MBU='").append(mediaBaseUrl).append("';\n");
        sb.append("var SEL=null;\n");
        sb.append("var ACTIVE_PAGE=null;\n");
        sb.append("var PAGE_COUNT=0;\n");
        sb.append("var CTX_FOR=null;\n");

        // Init: create first page
        sb.append("window.onload=function(){\n");
        sb.append("  addPage();\n");
        sb.append("};\n");

        // Add page
        sb.append("function addPage(){\n");
        sb.append("  PAGE_COUNT++;\n");
        sb.append("  var page=document.createElement('div');\n");
        sb.append("  page.className='page';\n");
        sb.append("  page.id='page-'+PAGE_COUNT;\n");
        sb.append("  var ed=document.createElement('div');\n");
        sb.append("  ed.className='page-editor';\n");
        sb.append("  ed.contentEditable='true';\n");
        sb.append("  ed.spellcheck=true;\n");
        sb.append("  ed.dataset.page=PAGE_COUNT;\n");
        sb.append("  ed.addEventListener('focus',function(){ setActivePage(page); });\n");
        sb.append("  ed.addEventListener('contextmenu',function(e){ showCtx(e,null); });\n");
        sb.append("  page.appendChild(ed);\n");
        sb.append("  document.getElementById('pages').appendChild(page);\n");
        sb.append("  addThumb(PAGE_COUNT,page);\n");
        sb.append("  setActivePage(page);\n");
        sb.append("  setTimeout(function(){ ed.focus(); },100);\n");
        sb.append("  return page;\n");
        sb.append("}\n");

        // Add sidebar thumbnail
        sb.append("function addThumb(num,page){\n");
        sb.append("  var t=document.createElement('div');\n");
        sb.append("  t.className='page-thumb';\n");
        sb.append("  t.id='thumb-'+num;\n");
        sb.append("  t.title='Page '+num;\n");
        sb.append("  t.onclick=function(){ page.scrollIntoView({behavior:'smooth'}); setActivePage(page); };\n");
        sb.append("  var n=document.createElement('div');\n");
        sb.append("  n.className='pnum'; n.textContent=num;\n");
        sb.append("  t.appendChild(n);\n");
        sb.append("  document.getElementById('page-thumbs').appendChild(t);\n");
        sb.append("}\n");

        // Set active page
        sb.append("function setActivePage(page){\n");
        sb.append("  ACTIVE_PAGE=page;\n");
        sb.append("  document.querySelectorAll('.page-thumb').forEach(function(t){ t.classList.remove('active'); });\n");
        sb.append("  var num=page.id.replace('page-','');\n");
        sb.append("  var thumb=document.getElementById('thumb-'+num);\n");
        sb.append("  if(thumb) thumb.classList.add('active');\n");
        sb.append("}\n");

        // Get active editor
        sb.append("function getEd(){\n");
        sb.append("  if(ACTIVE_PAGE) return ACTIVE_PAGE.querySelector('.page-editor');\n");
        sb.append("  return document.querySelector('.page-editor');\n");
        sb.append("}\n");

        // execCommand
        sb.append("function execCmd(cmd,val){\n");
        sb.append("  var ed=getEd(); if(ed) ed.focus();\n");
        sb.append("  document.execCommand(cmd,false,val||null);\n");
        sb.append("}\n");

        // get/set content (serialise all pages)
        sb.append("function getContent(){\n");
        sb.append("  var pages=[];\n");
        sb.append("  document.querySelectorAll('.page').forEach(function(page){\n");
        sb.append("    var ed=page.querySelector('.page-editor');\n");
        sb.append("    var fels=[];\n");
        sb.append("    page.querySelectorAll('.fel').forEach(function(el){\n");
        sb.append("      fels.push({cls:el.className.replace(' sel','').trim(),\n");
        sb.append("        html:el.innerHTML,left:el.style.left,top:el.style.top,\n");
        sb.append("        width:el.style.width,height:el.style.height,rot:el.dataset.rot||'0'});\n");
        sb.append("    });\n");
        sb.append("    pages.push({text:ed?ed.innerHTML:'',fels:fels});\n");
        sb.append("  });\n");
        sb.append("  return JSON.stringify(pages);\n");
        sb.append("}\n");

        sb.append("function setContent(json){\n");
        sb.append("  try{\n");
        sb.append("    var pages=JSON.parse(json);\n");
        sb.append("    document.getElementById('pages').innerHTML='';\n");
        sb.append("    document.getElementById('page-thumbs').innerHTML='';\n");
        sb.append("    PAGE_COUNT=0; ACTIVE_PAGE=null;\n");
        sb.append("    pages.forEach(function(pd){\n");
        sb.append("      var page=addPage();\n");
        sb.append("      var ed=page.querySelector('.page-editor');\n");
        sb.append("      ed.innerHTML=pd.text||'';\n");
        sb.append("      if(pd.fels) pd.fels.forEach(function(f){\n");
        sb.append("        var el=document.createElement('div');\n");
        sb.append("        el.className=f.cls;\n");
        sb.append("        el.innerHTML=f.html;\n");
        sb.append("        el.style.cssText='position:absolute;cursor:move;z-index:10;left:'+f.left+';top:'+f.top+';width:'+f.width+';height:'+f.height;\n");
        sb.append("        el.dataset.rot=f.rot;\n");
        sb.append("        if(f.rot&&f.rot!='0') el.style.transform='rotate('+f.rot+'deg)';\n");
        sb.append("        addHandles(el); setupFel(el); page.appendChild(el);\n");
        sb.append("      });\n");
        sb.append("    });\n");
        sb.append("    setActivePage(document.querySelector('.page'));\n");
        sb.append("  }catch(e){ var page=addPage(); page.querySelector('.page-editor').innerHTML=json||''; }\n");
        sb.append("}\n");

        // insert text — appends with newline, never overwrites
        sb.append("function insertText(text){\n");
        sb.append("  var ed=getEd(); if(!ed) return;\n");
        sb.append("  ed.focus();\n");
        sb.append("  var sel=window.getSelection();\n");
        sb.append("  if(!sel.rangeCount){\n");
        sb.append("    var r=document.createRange();\n");
        sb.append("    r.selectNodeContents(ed); r.collapse(false);\n");
        sb.append("    sel.removeAllRanges(); sel.addRange(r);\n");
        sb.append("  }\n");
        sb.append("  document.execCommand('insertText',false,'\\n'+text);\n");
        sb.append("  flash();\n");
        sb.append("}\n");

        // insert image — placed below existing content, not on top
        sb.append("function insertImage(src){\n");
        sb.append("  var page=ACTIVE_PAGE||document.querySelector('.page');\n");
        sb.append("  var existing=page.querySelectorAll('.fel');\n");
        sb.append("  var topOffset=200;\n");
        sb.append("  existing.forEach(function(e){ var b=parseInt(e.style.top)+(e.offsetHeight||200); if(b>topOffset) topOffset=b+20; });\n");
        sb.append("  var el=makeFel(80,topOffset,400,280);\n");
        sb.append("  var img=document.createElement('img'); img.src=src;\n");
        sb.append("  el.insertBefore(img,el.firstChild);\n");
        sb.append("  page.appendChild(el); doSelect(el); flash();\n");
        sb.append("}\n");

        // insert video
        sb.append("function insertVideo(src){\n");
        sb.append("  var page=ACTIVE_PAGE||document.querySelector('.page');\n");
        sb.append("  var existing=page.querySelectorAll('.fel');\n");
        sb.append("  var topOffset=200;\n");
        sb.append("  existing.forEach(function(e){ var b=parseInt(e.style.top)+(e.offsetHeight||280); if(b>topOffset) topOffset=b+20; });\n");
        sb.append("  var el=makeFel(80,topOffset,480,300);\n");
        sb.append("  var vid=document.createElement('video');\n");
        sb.append("  vid.src=src; vid.controls=true; vid.style.pointerEvents='none';\n");
        sb.append("  el.insertBefore(vid,el.firstChild);\n");
        sb.append("  page.appendChild(el); doSelect(el); flash();\n");
        sb.append("}\n");

        // insert text box
        sb.append("function insertTextBox(){\n");
        sb.append("  var page=ACTIVE_PAGE||document.querySelector('.page');\n");
        sb.append("  var el=makeFel(100,100,200,80);\n");
        sb.append("  el.classList.add('tbox');\n");
        sb.append("  var inner=document.createElement('div');\n");
        sb.append("  inner.className='tbox-inner'; inner.contentEditable='true';\n");
        sb.append("  inner.textContent='Text Box';\n");
        sb.append("  el.insertBefore(inner,el.firstChild);\n");
        sb.append("  page.appendChild(el); doSelect(el);\n");
        sb.append("}\n");

        // insert link box — CLEAN: only label shown, path stored as data attribute
        sb.append("function insertLinkBox(rawPath){\n");
        sb.append("  var page=ACTIVE_PAGE||document.querySelector('.page');\n");
        sb.append("  var el=makeFel(100,100,0,0);\n");
        sb.append("  el.style.width='auto'; el.style.height='auto';\n");
        sb.append("  el.classList.add('lbox');\n");
        sb.append("  el.dataset.path=rawPath;\n");
        sb.append("  var parts=rawPath.replace(/\\\\/g,'/').split('/');\n");
        sb.append("  var name=parts[parts.length-1]||rawPath;\n");
        sb.append("  var lb=document.createElement('div');\n");
        sb.append("  lb.className='lbox-label'; lb.contentEditable='true';\n");
        sb.append("  lb.textContent=name;\n");
        sb.append("  el.insertBefore(lb,el.firstChild);\n");
        sb.append("  page.appendChild(el); doSelect(el);\n");
        sb.append("}\n");

        // delete selected
        sb.append("function deleteSelected(){\n");
        sb.append("  hideCtx();\n");
        sb.append("  if(SEL){ SEL.remove(); SEL=null; }\n");
        sb.append("}\n");

        // edit link label
        sb.append("function editLinkLabel(){\n");
        sb.append("  hideCtx();\n");
        sb.append("  if(SEL){\n");
        sb.append("    var lb=SEL.querySelector('.lbox-label');\n");
        sb.append("    if(lb){ lb.focus(); document.execCommand('selectAll'); }\n");
        sb.append("  }\n");
        sb.append("}\n");

        // make floating element
        sb.append("function makeFel(x,y,w,h){\n");
        sb.append("  var el=document.createElement('div');\n");
        sb.append("  el.className='fel';\n");
        sb.append("  el.style.left=x+'px'; el.style.top=y+'px';\n");
        sb.append("  if(w>0) el.style.width=w+'px';\n");
        sb.append("  if(h>0) el.style.height=h+'px';\n");
        sb.append("  el.dataset.rot='0';\n");
        sb.append("  addHandles(el); setupFel(el);\n");
        sb.append("  return el;\n");
        sb.append("}\n");

        // setupFel — drag + select + right click
        sb.append("function setupFel(el){\n");
        sb.append("  el.addEventListener('contextmenu',function(e){ e.preventDefault(); e.stopPropagation(); showCtx(e,el); });\n");
        sb.append("  el.addEventListener('mousedown',function(e){\n");
        sb.append("    if(e.button===2) return;\n");
        sb.append("    var t=e.target;\n");
        sb.append("    if(t.classList.contains('rh')||t.classList.contains('rrot')) return;\n");
        sb.append("    if(t.classList.contains('tbox-inner')||t.classList.contains('lbox-label')) return;\n");
        sb.append("    e.preventDefault(); e.stopPropagation();\n");
        sb.append("    doSelect(el);\n");
        sb.append("    var ox=e.clientX,oy=e.clientY;\n");
        sb.append("    var ol=parseInt(el.style.left)||0,ot=parseInt(el.style.top)||0;\n");
        sb.append("    function mm(e){ el.style.left=(ol+e.clientX-ox)+'px'; el.style.top=(ot+e.clientY-oy)+'px'; }\n");
        sb.append("    function mu(){ document.removeEventListener('mousemove',mm); document.removeEventListener('mouseup',mu); }\n");
        sb.append("    document.addEventListener('mousemove',mm);\n");
        sb.append("    document.addEventListener('mouseup',mu);\n");
        sb.append("  });\n");
        sb.append("}\n");

        // select
        sb.append("function doSelect(el){\n");
        sb.append("  if(SEL&&SEL!==el) SEL.classList.remove('sel');\n");
        sb.append("  SEL=el; el.classList.add('sel');\n");
        sb.append("}\n");

        // click outside deselects
        sb.append("document.addEventListener('mousedown',function(e){\n");
        sb.append("  if(SEL&&!SEL.contains(e.target)){ SEL.classList.remove('sel'); SEL=null; }\n");
        sb.append("  if(!e.target.closest('#ctx')) hideCtx();\n");
        sb.append("});\n");

        // add handles
        sb.append("function addHandles(el){\n");
        sb.append("  ['nw','n','ne','e','se','s','sw','w'].forEach(function(d){\n");
        sb.append("    var h=document.createElement('div');\n");
        sb.append("    h.className='rh '+d;\n");
        sb.append("    h.addEventListener('mousedown',function(e){ e.preventDefault(); e.stopPropagation(); doResize(e,el,d); });\n");
        sb.append("    el.appendChild(h);\n");
        sb.append("  });\n");
        sb.append("  var rot=document.createElement('div'); rot.className='rrot';\n");
        sb.append("  rot.addEventListener('mousedown',function(e){ e.preventDefault(); e.stopPropagation(); doRotate(e,el); });\n");
        sb.append("  el.appendChild(rot);\n");
        sb.append("}\n");

        // resize
        sb.append("function doResize(e,el,dir){\n");
        sb.append("  var sx=e.clientX,sy=e.clientY;\n");
        sb.append("  var sw=el.offsetWidth,sh=el.offsetHeight;\n");
        sb.append("  var sl=parseInt(el.style.left)||0,st=parseInt(el.style.top)||0;\n");
        sb.append("  function mm(e){\n");
        sb.append("    var dx=e.clientX-sx,dy=e.clientY-sy,nw=sw,nh=sh,nl=sl,nt=st;\n");
        sb.append("    if(dir.indexOf('e')>=0) nw=Math.max(60,sw+dx);\n");
        sb.append("    if(dir.indexOf('s')>=0) nh=Math.max(40,sh+dy);\n");
        sb.append("    if(dir.indexOf('w')>=0){nw=Math.max(60,sw-dx);nl=sl+sw-nw;}\n");
        sb.append("    if(dir.indexOf('n')>=0){nh=Math.max(40,sh-dy);nt=st+sh-nh;}\n");
        sb.append("    el.style.width=nw+'px';el.style.height=nh+'px';\n");
        sb.append("    el.style.left=nl+'px';el.style.top=nt+'px';\n");
        sb.append("  }\n");
        sb.append("  function mu(){document.removeEventListener('mousemove',mm);document.removeEventListener('mouseup',mu);}\n");
        sb.append("  document.addEventListener('mousemove',mm);document.addEventListener('mouseup',mu);\n");
        sb.append("}\n");

        // rotate
        sb.append("function doRotate(e,el){\n");
        sb.append("  var r=el.getBoundingClientRect();\n");
        sb.append("  var cx=r.left+r.width/2,cy=r.top+r.height/2;\n");
        sb.append("  var base=parseFloat(el.dataset.rot)||0;\n");
        sb.append("  var sa=Math.atan2(e.clientY-cy,e.clientX-cx);\n");
        sb.append("  function mm(e){\n");
        sb.append("    var a=Math.atan2(e.clientY-cy,e.clientX-cx);\n");
        sb.append("    var deg=base+(a-sa)*(180/Math.PI);\n");
        sb.append("    el.dataset.rot=deg; el.style.transform='rotate('+deg+'deg)';\n");
        sb.append("  }\n");
        sb.append("  function mu(){document.removeEventListener('mousemove',mm);document.removeEventListener('mouseup',mu);}\n");
        sb.append("  document.addEventListener('mousemove',mm);document.addEventListener('mouseup',mu);\n");
        sb.append("}\n");

        // context menu
        sb.append("function showCtx(e,el){\n");
        sb.append("  e.preventDefault(); CTX_FOR=el;\n");
        sb.append("  if(el) doSelect(el);\n");
        sb.append("  var lsep=document.getElementById('ctx-link-sep');\n");
        sb.append("  var ledit=document.getElementById('ctx-edit-link');\n");
        sb.append("  var isLink=el&&el.classList.contains('lbox');\n");
        sb.append("  lsep.style.display=isLink?'block':'none';\n");
        sb.append("  ledit.style.display=isLink?'flex':'none';\n");
        sb.append("  var ctx=document.getElementById('ctx');\n");
        sb.append("  ctx.style.display='block';\n");
        sb.append("  ctx.style.left=e.clientX+'px'; ctx.style.top=e.clientY+'px';\n");
        sb.append("}\n");
        sb.append("function hideCtx(){ document.getElementById('ctx').style.display='none'; }\n");
        sb.append("document.addEventListener('contextmenu',function(e){ e.preventDefault(); });\n");

        // cut copy paste delete
        sb.append("function doCut(){ hideCtx(); document.execCommand('cut'); }\n");
        sb.append("function doCopy(){ hideCtx(); document.execCommand('copy'); }\n");
        sb.append("function doPaste(){ hideCtx(); var ed=getEd(); if(ed){ ed.focus(); document.execCommand('paste'); } }\n");

        // flash badge
        sb.append("function flash(){ var b=document.getElementById('badge'); b.classList.add('show'); setTimeout(function(){ b.classList.remove('show'); },1500); }\n");

        sb.append("</script></body></html>\n");
        return sb.toString();
    }
}
