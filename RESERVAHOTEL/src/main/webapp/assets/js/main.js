(function(){
  // menu mobile
  var t=document.querySelector('.menu-toggle'),n=document.querySelector('.nav-links');
  if(t&&n){t.addEventListener('click',function(){var o=n.classList.toggle('open');t.setAttribute('aria-expanded',o)})}
  // confirmation avant action sensible : <form data-confirm="Message">
  document.querySelectorAll('form[data-confirm]').forEach(function(f){
    f.addEventListener('submit',function(e){if(!confirm(f.dataset.confirm))e.preventDefault()})});
  // dates : pas de date passée, départ après arrivée
  var today=new Date().toISOString().slice(0,10);
  document.querySelectorAll('input[type=date][name=arrivee]').forEach(function(a){
    var form=a.form,d=form&&form.querySelector('input[type=date][name=depart]');
    a.min=today;if(d)d.min=a.value||today;
    a.addEventListener('change',function(){
      if(!d)return;var nx=new Date(a.value);nx.setDate(nx.getDate()+1);
      d.min=nx.toISOString().slice(0,10);if(d.value&&d.value<=a.value)d.value='';calc()});
    if(d)d.addEventListener('change',calc)});
  // calcul du prix sur le formulaire de réservation : <form data-price="50000">
  function calc(){
    var f=document.querySelector('form[data-price]');if(!f)return;
    var a=f.querySelector('[name=arrivee]').value,d=f.querySelector('[name=depart]').value,o=document.getElementById('total');
    if(!a||!d||d<=a){o.textContent='-';return}
    var nights=Math.round((new Date(d)-new Date(a))/86400000),total=nights*Number(f.dataset.price);
    o.textContent=nights+' nuit'+(nights>1?'s':'')+' : '+total.toLocaleString('fr-FR')+' Ar';
  }
  calc();
  // le mot de passe de confirmation doit correspondre
  document.querySelectorAll('form[data-match]').forEach(function(f){
    var p=f.querySelector('[name=mot_de_passe],[name=nouveau_mot_de_passe]'),c=f.querySelector('[name=confirmation]');
    function chk(){c.setCustomValidity(c.value&&c.value!==p.value?'Les mots de passe ne correspondent pas.':'')}
    p.addEventListener('input',chk);c.addEventListener('input',chk)});
})();
