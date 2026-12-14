const API = window.API_BASE || "/api";
const grid = document.getElementById("productGrid");
const authModal = document.getElementById("authModal");
const bookingModal = document.getElementById("bookingModal");
let authMode = "login", selectedProduct = null, currentUser = null;

const localProducts = [
 {id:1,name:"Dairy Milk Signature",description:"Creamy milk chocolate with a smooth, rich finish.",price:2000,image:"assets/dairy-milk.jpg"},
 {id:2,name:"Golden Hazelnut Pralines",description:"Crunchy roasted hazelnut centres wrapped in chocolate.",price:2500,image:"assets/ferrero-rocher.jpg"},
 {id:3,name:"Caramel Crunch Chocolate",description:"A delicious blend of caramel, peanuts and chocolate.",price:3500,image:"assets/snickers.jpg"},
 {id:4,name:"KitKat Premium Box",description:"Crisp wafer layers covered in silky chocolate.",price:3000,image:"assets/kitkat.jpg"}
];
function money(n){return "₹"+Number(n).toLocaleString("en-IN")}
function showNotice(el,msg,isError=false){el.textContent=msg;el.style.color=isError?"#ff9a8c":"#ffd27c"}
function openAuth(mode="login"){authMode=mode;renderAuth();authModal.classList.remove("hidden")}
function closeModal(modal){modal.classList.add("hidden")}
function renderAuth(){
 document.getElementById("authTitle").textContent=authMode==="login"?"Welcome Back":"Create Your Account";
 document.getElementById("authSubtitle").textContent=authMode==="login"?"Login to book your chocolates.":"Register once, then login to reserve your chocolates.";
 document.getElementById("nameWrap").classList.toggle("hidden",authMode==="login");
 document.getElementById("fullName").required=authMode==="register";
 document.getElementById("authSubmit").textContent=authMode==="login"?"Login":"Create Account";
 document.getElementById("switchLine").innerHTML=authMode==="login"?'New here? <a href="#" id="switchAuth">Create an account</a>':'Already registered? <a href="#" id="switchAuth">Login</a>';
 document.getElementById("switchAuth").onclick=e=>{e.preventDefault();authMode=authMode==="login"?"register":"login";renderAuth();showNotice(document.getElementById("authNotice"),"")};
 showNotice(document.getElementById("authNotice"),"");
}
async function api(path,options={}){
 const token=localStorage.getItem("chocoToken");
 const headers={"Content-Type":"application/json",...(options.headers||{})};
 if(token)headers.Authorization="Bearer "+token;
 const response=await fetch(API+path,{...options,headers});
 const raw=await response.text();let data={};
 try{data=raw?JSON.parse(raw):{message:"Server returned an empty response."}}catch{throw new Error("Unexpected server response. Check Spring Boot logs.");}
 if(!response.ok)throw new Error(data.message||"Request failed ("+response.status+")");
 return data;
}
function renderProducts(products){
 grid.innerHTML="";
 products.forEach(p=>{
  const card=document.createElement("article");card.className="product-card";
  const img=document.createElement("img");img.src=p.image;img.alt=p.name;img.onerror=()=>img.src="assets/chocolate-hero.jpg";
  const h=document.createElement("h3");h.textContent=p.name;
  const desc=document.createElement("p");desc.textContent=p.description;
  const price=document.createElement("div");price.className="price";price.textContent=money(p.price);
  const btn=document.createElement("button");btn.className="gold-btn";btn.textContent="🛒 Book Now";btn.onclick=()=>startBooking(p);
  card.append(img,h,desc,price,btn);grid.append(card);
 });
}
async function loadProducts(){try{const data=await api("/products");renderProducts(data)}catch(e){renderProducts(localProducts);console.warn(e.message)}}
function startBooking(p){selectedProduct=p;if(!localStorage.getItem("chocoToken")){openAuth("login");showNotice(document.getElementById("authNotice"),"Please login or create an account before booking.");return}
 document.getElementById("bookingProduct").textContent=p.name+" — "+money(p.price);document.getElementById("bookingDate").min=new Date().toISOString().slice(0,10);showNotice(document.getElementById("bookingNotice"),"");bookingModal.classList.remove("hidden")}
document.getElementById("authForm").addEventListener("submit",async e=>{
 e.preventDefault();const notice=document.getElementById("authNotice");showNotice(notice,"Please wait...");
 const payload={email:document.getElementById("email").value.trim(),password:document.getElementById("password").value};
 if(authMode==="register")payload.fullName=document.getElementById("fullName").value.trim();
 try{const result=await api(authMode==="login"?"/auth/login":"/auth/register",{method:"POST",body:JSON.stringify(payload)});
 if(authMode==="register"){showNotice(notice,"Account created successfully. You can now login.");authMode="login";renderAuth();document.getElementById("email").value=payload.email;return}
 localStorage.setItem("chocoToken",result.token);currentUser=result;closeModal(authModal);
 if(selectedProduct)startBooking(selectedProduct);
 }catch(err){showNotice(notice,err.message,true)}
});
document.getElementById("bookingForm").addEventListener("submit",async e=>{
 e.preventDefault();const notice=document.getElementById("bookingNotice");showNotice(notice,"Submitting booking...");
 try{const result=await api("/bookings",{method:"POST",body:JSON.stringify({productId:selectedProduct.id,quantity:Number(document.getElementById("quantity").value),bookingDate:document.getElementById("bookingDate").value,phone:document.getElementById("phone").value.trim()})});
 showNotice(notice,"Booking confirmed! Booking ID: "+result.id);e.target.reset();
 }catch(err){showNotice(notice,err.message,true)}
});
document.getElementById("loginNav").onclick=e=>{e.preventDefault();openAuth("login")};
document.getElementById("logoutNav").onclick=async e=>{e.preventDefault();try{await api("/auth/logout",{method:"POST"})}catch(_){}localStorage.removeItem("chocoToken");currentUser=null;alert("You have been logged out.")};
document.getElementById("accountCta").onclick=()=>openAuth("register");
document.querySelectorAll("[data-close]").forEach(b=>b.onclick=()=>{closeModal(authModal);closeModal(bookingModal)});
[authModal,bookingModal].forEach(m=>m.addEventListener("click",e=>{if(e.target===m)closeModal(m)}));
document.getElementById("menuToggle").onclick=()=>document.getElementById("navLinks").classList.toggle("open");
loadProducts();
