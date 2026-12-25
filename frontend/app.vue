<script setup lang="ts">
type Opportunity = {id:string; name:string; unitPrice:number; unitsLeft:number; returnMin:number; returnMax:number; risk:string; lockMonths:number; exitTerms:string}
type BudgetLine = {id:string; units:number; cost:number; remaining:number}
type Answer = {answer:string; sources:string[]; mode:string}
type Message = {role:'user'|'assistant'; text:string; sources?:string[]; mode?:string}
const {data, error, pending, refresh} = await useFetch<Opportunity[]>('/api/opportunities', {default:()=>[]})
const all = computed(()=>data.value || [])
const chosen = ref<string[]>([])
const comparison = computed(()=>all.value.filter(o=>chosen.value.includes(o.id)))
watch(all, a=>{ if (!chosen.value.length) chosen.value=a.map(o=>o.id) },{immediate:true})
const budget = ref(100000)
const results = ref<BudgetLine[]>([])
const budgetLoading = ref(false)
const budgetError = ref('')
const money=(amount:number)=>new Intl.NumberFormat('en-IN',{style:'currency',currency:'INR',maximumFractionDigits:0}).format(amount)
const names:Record<string,string>={'OPP-101':'Cold storage','OPP-102':'Whisky casks','OPP-103':'Independent films'}
const icons:Record<string,string>={'OPP-101':'❄','OPP-102':'◈','OPP-103':'▣'}
const messages=ref<Message[]>([])
const question=ref('')
const busy=ref(false)
const chat=ref<HTMLElement>()
const suggestions=['Compare all three opportunities','Which has the lowest risk?','Can I withdraw early?','What can I buy with ₹100000?']
function toggle(id:string){chosen.value=chosen.value.includes(id)?chosen.value.filter(x=>x!==id):[...chosen.value,id]}
async function calculate(){
  if (!Number.isInteger(budget.value)||budget.value<0||budget.value>1e9){budgetError.value='Enter a whole-rupee amount from 0 to 1,000,000,000.';return}
  budgetLoading.value=true;budgetError.value='';results.value=[]
  try{results.value=await $fetch<BudgetLine[]>('/api/budget',{method:'POST',body:{amount:budget.value}})}
  catch{budgetError.value='The calculator is unavailable. Please retry.'}
  finally{budgetLoading.value=false}
}
async function send(prompt=question.value){
  const value=prompt.trim()
  if(!value||value.length>1000||busy.value)return
  messages.value.push({role:'user',text:value});question.value='';busy.value=true
  try{
    const answer=await $fetch<Answer>('/api/ask',{method:'POST',body:{question:value}})
    messages.value.push({role:'assistant',text:answer.answer,sources:answer.sources,mode:answer.mode})
  }catch{messages.value.push({role:'assistant',text:'Could not reach the assistant. Please try again.'})}
  finally{busy.value=false;await nextTick();chat.value?.scrollTo({top:chat.value.scrollHeight,behavior:'smooth'})}
}
</script>
<template>
  <div class="shell">
    <aside class="sidebar">
      <div class="brand"><span class="logo">S<span>↗</span></span><div>SmartInvest<small>OPPORTUNITY LAB</small></div></div>
      <nav aria-label="Workspace navigation">
        <span class="nav-label">WORKSPACE</span>
        <a href="#overview" class="active"><span>◫</span> Overview</a>
        <a href="#compare"><span>⇄</span> Compare</a>
        <a href="#budget"><span>▤</span> Budget planner</a>
        <a href="#assistant"><span>✦</span> AI assistant</a>
      </nav>
      <div class="side-note"><span class="dot"></span> Sample dataset<small>Educational comparison only. No live prices or trading.</small></div>
    </aside>
    <main id="overview">
      <header class="top"><div><span class="eyebrow">INVESTMENT RESEARCH / EXPLORE</span><h1>Make informed comparisons.</h1><p>Explore alternative assets, understand tradeoffs and plan a budget.</p></div><div class="status"><span class="dot"></span> {{all.length}} opportunities</div></header>
      <div v-if="error" class="error" role="alert">Unable to load the investment catalog. <button @click="refresh()">Retry</button></div>
      <div v-else-if="pending" class="panel">Loading catalog…</div>
      <section class="hero"><div><span class="eyebrow">A CLEARER VIEW</span><h2>See the opportunity.<br>Understand the risk.</h2><p>Ask about lock-in, potential returns or availability using the supplied opportunity data.</p><a class="primary" href="#assistant">Ask the assistant <span>↗</span></a></div><div class="hero-art" aria-hidden="true"><i></i><i></i><i></i><i></i><div class="orbit"></div><b>↗</b></div></section>
      <div class="workspace">
        <div class="left">
          <section class="section" aria-labelledby="catalog-title"><div class="section-head"><div><h2 id="catalog-title">Explore opportunities</h2><p>Three sample alternatives from the assessment.</p></div></div>
          <div class="cards">
            <article v-for="o in all" :key="o.id" class="investment">
              <div class="card-top"><div class="asset" :class="o.risk.toLowerCase()">{{icons[o.id]}}</div><span class="risk" :class="o.risk.toLowerCase()">{{o.risk}} RISK</span></div>
              <small class="mono">{{o.id}}</small><h3>{{o.name}}</h3>
              <div class="ret">{{o.returnMin}}–{{o.returnMax}}<span>%</span></div><small>Expected return range</small>
              <div class="metrics"><div><small>Unit price</small><b>{{money(o.unitPrice)}}</b></div><div><small>Lock-in</small><b>{{o.lockMonths}} mo</b></div><div><small>Available</small><b>{{o.unitsLeft}} units</b></div></div>
              <p class="terms">{{o.exitTerms}}</p><button class="outline" :aria-pressed="chosen.includes(o.id)" @click="toggle(o.id)">{{chosen.includes(o.id)?'✓ In comparison':'+ Add to comparison'}}</button>
            </article>
          </div></section>
          <section id="compare" class="panel section"><div class="section-head"><div><h2>Compare side by side</h2><p>Choose opportunities above to change this view.</p></div></div>
            <div v-if="!comparison.length" class="empty">Select an opportunity to compare.</div>
            <div v-else class="table-wrap"><table><thead><tr><th>Metric</th><th v-for="o in comparison" :key="o.id">{{names[o.id]}}</th></tr></thead><tbody>
              <tr><th>Expected return</th><td v-for="o in comparison" :key="o.id">{{o.returnMin}}–{{o.returnMax}}%</td></tr>
              <tr><th>Unit price</th><td v-for="o in comparison" :key="o.id">{{money(o.unitPrice)}}</td></tr>
              <tr><th>Risk</th><td v-for="o in comparison" :key="o.id"><span class="risk" :class="o.risk.toLowerCase()">{{o.risk}}</span></td></tr>
              <tr><th>Lock-in</th><td v-for="o in comparison" :key="o.id">{{o.lockMonths}} months</td></tr>
              <tr><th>Units available</th><td v-for="o in comparison" :key="o.id">{{o.unitsLeft}}</td></tr>
              <tr><th>Exit / special terms</th><td v-for="o in comparison" :key="o.id">{{o.exitTerms}}</td></tr>
            </tbody></table></div></section>
          <section id="budget" class="panel section"><div class="section-head"><div><h2>Budget planner</h2><p>Calculate whole units for each asset independently.</p></div></div>
            <form class="budget-form" @submit.prevent="calculate"><label for="amount">Available budget (INR)<input id="amount" v-model.number="budget" type="number" min="0" max="1000000000" step="1" required @input="results=[]"></label><button class="primary" :disabled="budgetLoading">{{budgetLoading?'Calculating…':'Calculate'}}</button></form>
            <p v-if="budgetError" class="error" role="alert">{{budgetError}}</p>
            <div v-if="results.length" class="table-wrap"><table><thead><tr><th>Opportunity</th><th>Units</th><th>Cost</th><th>Unspent</th></tr></thead><tbody><tr v-for="r in results" :key="r.id"><td>{{names[r.id]}}</td><td>{{r.units}}</td><td>{{money(r.cost)}}</td><td>{{money(r.remaining)}}</td></tr></tbody></table></div>
          </section>
        </div>
        <section id="assistant" class="assistant panel"><div class="chat-head"><div class="spark">✦</div><div><h2>Research assistant</h2><small><span class="dot"></span> Catalog-grounded answers</small></div><button class="clear" title="Clear conversation" aria-label="Clear conversation" :disabled="busy" @click="messages=[]">↻</button></div>
          <div ref="chat" class="chat-body" aria-live="polite">
            <template v-if="!messages.length"><div class="greeting"><span class="spark big">✦</span><h3>What's on your mind?</h3><p>Ask about the three sample investments. Every financial figure comes from the catalog.</p></div><button v-for="s in suggestions" :key="s" class="prompt" @click="send(s)">{{s}} <span>↗</span></button></template>
            <article v-for="(m,i) in messages" :key="i" class="message" :class="m.role"><small>{{m.role==='user'?'YOU':m.mode==='ai-routed'?'AI-ROUTED · CATALOG':'CATALOG ASSISTANT'}}</small><p>{{m.text}}</p><div v-if="m.sources?.length" class="sources"><a v-for="s in m.sources" :key="s" href="#compare">{{s}}</a></div></article>
            <p v-if="busy" class="loading">Analyzing sample data…</p>
          </div>
          <form class="chat-form" @submit.prevent="send()"><label class="sr-only" for="question">Ask a question</label><textarea id="question" v-model="question" maxlength="1000" placeholder="Ask about an opportunity…" rows="2" @keydown.enter.exact.prevent="send()"></textarea><button class="primary send" aria-label="Send question" :disabled="busy||!question.trim()">↑</button></form>
          <small class="disclaimer">Educational information only. Expected returns are not guaranteed.</small>
        </section>
      </div>
      <footer>SmartInvest assessment demo · Sample data only · Return period unspecified · No real transactions</footer>
    </main>
  </div>
</template>
