const pages=['inicio','servicos','perfil','login'];
function showPage(name){
  if(!pages.includes(name)) return;
  document.querySelectorAll('.page').forEach(p=>p.classList.toggle('active',p.id===name));
  document.querySelectorAll('.nav button').forEach(b=>b.classList.toggle('active',b.dataset.page===name));
  window.scrollTo({top:0,behavior:'smooth'});
}
document.querySelectorAll('[data-page]').forEach(b=>b.addEventListener('click',()=>showPage(b.dataset.page)));
document.querySelectorAll('[data-go]').forEach(b=>b.addEventListener('click',()=>showPage(b.dataset.go)));
const slides=[...document.querySelectorAll('.slide')];
const dots=[...document.querySelectorAll('[data-slide]')];
let currentSlide=0;
function showSlide(index){
  currentSlide=(index+slides.length)%slides.length;
  slides.forEach((slide,i)=>slide.classList.toggle('active',i===currentSlide));
  dots.forEach((dot,i)=>dot.classList.toggle('active',i===currentSlide));
}
document.getElementById('prevSlide').addEventListener('click',()=>showSlide(currentSlide-1));
document.getElementById('nextSlide').addEventListener('click',()=>showSlide(currentSlide+1));
dots.forEach(dot=>dot.addEventListener('click',()=>showSlide(Number(dot.dataset.slide))));
setInterval(()=>showSlide(currentSlide+1),6000);

document.querySelectorAll('form').forEach(form=>form.addEventListener('submit',e=>{
  e.preventDefault();
  const notice=document.getElementById(form.id==='bookingForm'?'bookingNotice':form.id==='profileForm'?'profileNotice':'loginNotice');
  notice.style.display='block';
  notice.textContent=form.id==='bookingForm'?'Solicitação preenchida! Para receber agendamentos de verdade, conecte este formulário a um sistema ou WhatsApp.':form.id==='profileForm'?'Dados preenchidos nesta demonstração. Para salvar permanentemente, será necessário conectar um banco de dados.':'Formulário de demonstração. O login real precisa de autenticação e banco de dados.';
}));