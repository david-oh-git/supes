
import SwiftUI
import Shared

struct SearchView: View {
    
    @Binding var path: [String]
    
    @StateObject
    var viewModel: SearchViewModel = SearchViewModel()
    
    @State
    private var alertMessage: String? = nil
    
    var body: some View {
        SearchViewContent(
            state: viewModel.state,
            onIntent: viewModel.onIntent
        ).onReceive(viewModel.effect) { effect in
            switch effect {
                case let .navigateToHero(id):
                    path.append(id)
                
                case let .showError(error):
                    alertMessage = I18nUtil().getErrorMessage(error: error).localized()
            }
        }
        .alert(
            alertMessage ?? "",
            isPresented: Binding(
                get: { alertMessage != nil },
                set: { if !$0 { alertMessage = nil } }
            )
        ) {
            Button("OK", role: .cancel) { }
        }
    } // END body
    
} // END SearchView

struct SearchViewContent: View {
    
    let state: SearchState
    let onIntent: (SearchIntent) -> Void
    
    private var queryBinding: Binding<String> {
        Binding(
            get: { state.query },
            set: { onIntent(.queryChanged($0)) }
        )
    }
    
    var body: some View {
        
        VStack(
            alignment: .center
        ) {
            Text(I18nUtil().getWelcomeMessage().localized())
                .headlineSmallStyle()
            
            SupesSpacer(height: 24)
            
            SupesTextField(
                placeholder: I18nUtil().getSearchHint().localized(),
                text: queryBinding,
                errorMessage: state.queryError
                ? I18nUtil().getSearchQueryError().localized()
                : nil,
                isLoading: state.isLoading,
                submitLabel: .search,
                trailingIcon: "magnifyingglass",
                trailingIconLabel: I18nUtil().getSearchButtonDescription().localized(),
                trailingAction: { onIntent(.searchSubmitted) },
                identifiers: .init("search.field"),
                style: .search,
                onSubmit: { onIntent(.searchSubmitted) }
            )
            
            if state.isLoading {
                SupesSpacer(height: 16)
                SupesLoading()
            } else if !state.heroes.isEmpty {
                heroesHeader
                
                ScrollView {
                    ForEach(state.heroes, id: \.id) { hero in
                        HeroItem(
                            hero: hero,
                            onClick: { onIntent(.heroSelected(hero.id)) }
                        )
                    }
                }
                
            }
        }.padding(16)
    } // END body
    
    private var heroesHeader: some View {
        HStack(spacing: 8) {
            Rectangle()
                .fill(Color.secondary)
                .frame(height: 1)
            
            Text(I18nUtil().getHeroesTitle().localized())
                .titleSmallStyle()
            
            Rectangle()
                .fill(Color.secondary)
                .frame(height: 1)
        }
        .padding(.vertical, 4)
    } // END heroesHeader
    
} // END SearchViewContent

struct HeroItem: View {
    
    let hero: SuperHero
    let onClick: () -> Void
    
    var body: some View {
        Button(action: onClick) {
            VStack(alignment: .leading, spacing: 4) {
                Text(hero.name)
                    .titleMediumStyle()
                    .frame(maxWidth: .infinity, alignment: .leading)
                
                Text(hero.connections?.groupAffiliation ?? "Unknown")
                    .bodySmallStyle()
                    .foregroundStyle(.secondary)
                    .lineLimit(2)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
            .padding(8)
            .frame(maxWidth: .infinity)
            .background(Color(.systemGray6))
            .clipShape(RoundedRectangle(cornerRadius: 8))
            .padding(.vertical, 4)
        }
        .buttonStyle(.plain)
    } // END body
    
} // END HeroItem

#Preview {
    KoinPreview {
        SearchViewContent(
            state: SearchState(
                heroes: [
                    SuperHero(
                        id: "1",
                        name: "Batman",
                        powerStats: nil,
                        biography: nil,
                        appearance: nil,
                        work: nil,
                        connections: nil,
                        image: nil
                    ),
                    SuperHero(
                        id: "2",
                        name: "Superman",
                        powerStats: nil,
                        biography: nil,
                        appearance: nil,
                        work: nil,
                        connections: nil,
                        image: nil
                    ),
                ]
            ),
            onIntent: { _ in }
        )
    }
}
