document.addEventListener('DOMContentLoaded',()=>{
 const {api,fazendaSelecionada}=window.AgroCicloAPI;
 const target=document.querySelector('#listaPedidos');
 async function refresh(){try{
  const jobs=await api('/api/trabalhos');target.replaceChildren();
  if(!jobs.length){target.textContent='Nenhum pedido nesta propriedade.';return;}
  for(const job of jobs){const row=document.createElement('p');row.textContent=`#${job.trabalhoId} · ${job.tipo} · ${job.estado} · ${job.mensagem||''} `;
   if(job.estado==='CONCLUIDO' && job.tipo==='RELATORIO'){for(const formato of ['pdf','csv']){const b=document.createElement('button');b.type='button';b.className='btnSecundario';b.textContent=formato.toUpperCase();b.addEventListener('click',async()=>{b.disabled=true;try{const headers={};if(fazendaSelecionada())headers['X-Fazenda-Id']=fazendaSelecionada();const response=await fetch(`/api/trabalhos/${job.trabalhoId}/relatorio?formato=${formato}`,{headers,credentials:'same-origin'});if(!response.ok)throw new Error('Falha ao baixar arquivo.');const url=URL.createObjectURL(await response.blob());const link=document.createElement('a');link.href=url;link.download=`agrociclo-${job.trabalhoId}.${formato}`;link.click();setTimeout(()=>URL.revokeObjectURL(url),1000);}catch(e){row.append(document.createTextNode(e.message));}finally{b.disabled=false;}});row.append(b);}}
   if(job.estado==='CONCLUIDO'&&job.tipo==='RESUMO'){const a=document.createElement('a');a.href='resumo.html?resumo='+job.trabalhoId;a.textContent='Revisar resumo';row.append(a);}
   target.append(row);
  }
 }catch(e){target.textContent=e.message;}}
 document.querySelector('#atualizarPedidos').addEventListener('click',refresh);refresh();
});
